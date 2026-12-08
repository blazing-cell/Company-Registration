
package com.company.company_management.service;

import java.util.List;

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

import jakarta.transaction.Transactional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;
    public CompanyService(
            CompanyRepository companyRepository,
            EmailService emailService,
            UserRepository userRepository) {

        this.companyRepository = companyRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }


    public Company createCompany(Company company) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You must be logged in to register a company.");
        }

        String email = authentication.getName();

        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found."));

        company.setOwner(owner);

        if (company.getGstin() != null
                && !company.getGstin().isBlank()
                && companyRepository.existsByGstin(company.getGstin())) {

            throw new IllegalArgumentException(
                    "A company with this GSTIN already exists.");
        }

        Company savedCompany = companyRepository.save(company);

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
    public void deleteCompany(Long id) {

        Company company = companyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company not found with id: " + id));

        if (company.isDeleted()) {
            throw new ResourceNotFoundException(
                    "Company not found with id: " + id);
        }

        company.setDeleted(true);
        companyRepository.save(company);
        ensureCanAccessCompany(company);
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


public Company updateCompany(Long id, Company updatedCompany) {

    Company existingCompany = companyRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Company not found with id: " + id));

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

    existingCompany.setName(updatedCompany.getName());
    existingCompany.setLegalName(updatedCompany.getLegalName());
    existingCompany.setTradeName(updatedCompany.getTradeName());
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

    ensureCanAccessCompany(existingCompany);
    return companyRepository.save(existingCompany);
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

}
