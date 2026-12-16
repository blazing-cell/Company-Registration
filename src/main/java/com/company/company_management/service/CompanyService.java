
package com.company.company_management.service;

import java.util.List;	
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import com.company.company_management.entity.CompanyAuditLog;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.company.company_management.entity.Company;
import com.company.company_management.exception.ResourceNotFoundException;
import com.company.company_management.repository.CompanyRepository;
import org.springframework.security.core.context.SecurityContextHolder;

import com.company.company_management.entity.User;
import com.company.company_management.repository.UserRepository;



@Service
public class CompanyService {

	private final CompanyAuditService companyAuditService;
	private final ObjectMapper objectMapper;
    private final CompanyRepository companyRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;
    public CompanyService(
            CompanyRepository companyRepository,
            EmailService emailService,
            UserRepository userRepository,
            CompanyAuditService companyAuditService,
            ObjectMapper objectMapper) {

        this.companyRepository = companyRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
        this.companyAuditService = companyAuditService;
        this.objectMapper = objectMapper;
    }


    @Transactional
    public Company createCompany(Company company) {

        User actor = getAuthenticatedUser();

        company.setOwner(actor);

        if (company.getGstin() != null
                && !company.getGstin().isBlank()
                && companyRepository.existsByGstin(company.getGstin())) {

            throw new IllegalArgumentException(
                    "A company with this GSTIN already exists.");
        }

        Company savedCompany = companyRepository.save(company);

        Map<String, Map<String, Object>> changes = new LinkedHashMap<>();

        snapshotCompany(savedCompany).forEach((field, value) -> {
            Map<String, Object> fieldChange = new LinkedHashMap<>();
            fieldChange.put("old", null);
            fieldChange.put("new", value);
            changes.put(field, fieldChange);
        });

        companyAuditService.record(
                savedCompany.getId(),
                "CREATED",
                actor.getId(),
                null,
                null,
                toJson(changes));

        if (savedCompany.getEmail() != null
                && !savedCompany.getEmail().isBlank()) {

            emailService.sendCompanySavedEmail(
                    savedCompany.getEmail(),
                    savedCompany.getName());
        }

        return savedCompany;
    }

    private User getAuthenticatedUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You must be logged in.");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found."));
    }

    private boolean isAdmin() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMIN"));
    }
    private Map<String, Object> snapshotCompany(Company company) {
        Map<String, Object> snapshot = new LinkedHashMap<>();

        snapshot.put("name", company.getName());
        snapshot.put("legalName", company.getLegalName());
        snapshot.put("tradeName", company.getTradeName());
        snapshot.put("registrationDate", company.getRegistrationDate());
        snapshot.put("gstin", company.getGstin());
        snapshot.put("pan", company.getPan());
        snapshot.put("type", company.getType());
        snapshot.put("status", company.getStatus());
        snapshot.put("address", company.getAddress());
        snapshot.put("country", company.getCountry());
        snapshot.put("state", company.getState());
        snapshot.put("city", company.getCity());
        snapshot.put("pincode", company.getPincode());
        snapshot.put("email", company.getEmail());
        snapshot.put("phone", company.getPhone());
        snapshot.put("website", company.getWebsite());

        return snapshot;
    }

    private Map<String, Map<String, Object>> findChanges(
            Map<String, Object> before,
            Map<String, Object> after) {

        Map<String, Map<String, Object>> changes = new LinkedHashMap<>();

        for (String field : before.keySet()) {
            Object oldValue = before.get(field);
            Object newValue = after.get(field);

            if (!Objects.equals(oldValue, newValue)) {
                Map<String, Object> values = new LinkedHashMap<>();
                values.put("old", oldValue);
                values.put("new", newValue);

                changes.put(field, values);
            }
        }

        return changes;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Failed to serialize company audit changes.",
                    exception);
        }
    }
    private void ensureCanAccessCompany(Company company) {
        if (isAdmin()) {
            return;
        }

        User user = getAuthenticatedUser();

        if (company.getOwner() == null
                || !company.getOwner().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Company not found.");
        }
    }

    public List<Company> getAllCompanies() {
        if (isAdmin()) {
            return companyRepository.findByDeletedFalse();
        }

        User user = getAuthenticatedUser();

        return companyRepository.findByOwner_IdAndDeletedFalse(user.getId());
    }
    @Transactional
    public void deleteCompany(Long id) {

        Company company = companyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company not found with id: " + id));

        ensureCanAccessCompany(company);

        if (company.isDeleted()) {
            throw new ResourceNotFoundException(
                    "Company not found with id: " + id);
        }

        User actor = getAuthenticatedUser();

        Map<String, Map<String, Object>> changes = new LinkedHashMap<>();

        Map<String, Object> deletedChange = new LinkedHashMap<>();
        deletedChange.put("old", false);
        deletedChange.put("new", true);

        changes.put("deleted", deletedChange);

        company.setDeleted(true);
        Company savedCompany = companyRepository.save(company);

        companyAuditService.record(
                savedCompany.getId(),
                "DELETED",
                actor.getId(),
                null,
                null,
                toJson(changes));
    }
    public Page<Company> getCompanies(Pageable pageable) {
        if (isAdmin()) {
            return companyRepository.findByDeletedFalse(pageable);
        }

        User user = getAuthenticatedUser();

        return companyRepository.findByOwner_IdAndDeletedFalse(
                user.getId(), pageable);
    }
    public Page<Company> searchCompanies(
            String search,
            String state,
            String status,
            String type,
            Pageable pageable) {

        if (isAdmin()) {
            return companyRepository.searchCompanies(
                    search, state, status, type, pageable);
        }

        User user = getAuthenticatedUser();

        return companyRepository.searchCompaniesByOwner(
                user.getId(),
                search,
                state,
                status,
                type,
                pageable);
    }


    @Transactional
    public Company updateCompany(Long id, Company updatedCompany) {

        Company existingCompany = companyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company not found with id: " + id));

        ensureCanAccessCompany(existingCompany);

        if (existingCompany.isDeleted()) {
            throw new ResourceNotFoundException(
                    "Company not found with id: " + id);
        }

        String newGstin = updatedCompany.getGstin();

        if (newGstin != null
                && !newGstin.isBlank()
                && !newGstin.equalsIgnoreCase(existingCompany.getGstin())
                && companyRepository.existsByGstin(newGstin)) {

            throw new IllegalArgumentException(
                    "A company with this GSTIN already exists.");
        }

        User actor = getAuthenticatedUser();

        Map<String, Object> before = snapshotCompany(existingCompany);

        existingCompany.setName(updatedCompany.getName());
        existingCompany.setLegalName(updatedCompany.getLegalName());
        existingCompany.setTradeName(updatedCompany.getTradeName());
        existingCompany.setRegistrationDate(
                updatedCompany.getRegistrationDate());
        existingCompany.setGstin(updatedCompany.getGstin());
        existingCompany.setPan(updatedCompany.getPan());
        existingCompany.setType(updatedCompany.getType());
        existingCompany.setStatus(updatedCompany.getStatus());
        existingCompany.setAddress(updatedCompany.getAddress());
        existingCompany.setCountry(updatedCompany.getCountry());
        existingCompany.setState(updatedCompany.getState());
        existingCompany.setCity(updatedCompany.getCity());
        existingCompany.setPincode(updatedCompany.getPincode());
        existingCompany.setEmail(updatedCompany.getEmail());
        existingCompany.setPhone(updatedCompany.getPhone());
        existingCompany.setWebsite(updatedCompany.getWebsite());

        Map<String, Object> after = snapshotCompany(existingCompany);

        Map<String, Map<String, Object>> changes =
                findChanges(before, after);

        Company savedCompany = companyRepository.save(existingCompany);

        if (!changes.isEmpty()) {

            boolean statusOnlyChange =
                    changes.size() == 1 && changes.containsKey("status");

            companyAuditService.record(
                    savedCompany.getId(),
                    statusOnlyChange ? "STATUS_CHANGED" : "UPDATED",
                    actor.getId(),
                    null,
                    null,
                    toJson(changes));
        }

        return savedCompany;
    }

public Company getCompanyById(Long id) {

    Company company = companyRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Company not found with id: " + id));

    if (company.isDeleted()) {
        throw new ResourceNotFoundException(
                "Company not found with id: " + id);
    }

    return company;
}
@Transactional
public Company assignUser(Long companyId, Long userId) {

    Company company = companyRepository.findById(companyId)
            .orElseThrow(() ->
                    new RuntimeException("Company not found"));

    User user = userRepository.findById(userId)
            .orElseThrow(() ->
                    new RuntimeException("User not found"));

    company.setOwner(user);

    return companyRepository.save(company);
}
public Page<CompanyAuditLog> getCompanyHistory(
        Long id,
        int page,
        int size) {

    if (page < 0 || size < 1 || size > 50) {
        throw new IllegalArgumentException(
                "Page must be non-negative and size must be between 1 and 50.");
    }

    Company company = companyRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Company not found with id: " + id));

    if (company.isDeleted()) {
        throw new ResourceNotFoundException(
                "Company not found with id: " + id);
    }

    ensureCanAccessCompany(company);

    return companyAuditService.getCompanyHistory(
            id,
            PageRequest.of(page, size));
}

}
