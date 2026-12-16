
package com.company.company_management.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.company_management.entity.Company;
import com.company.company_management.entity.CompanyRequest;
import com.company.company_management.entity.CompanyRequest.RequestStatus;
import com.company.company_management.entity.CompanyRequest.RequestType;
import com.company.company_management.entity.User;
import com.company.company_management.repository.CompanyRepository;
import com.company.company_management.repository.CompanyRequestRepository;
import com.company.company_management.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class CompanyRequestService {
	
	private final CompanyAuditService companyAuditService;
    private final CompanyRequestRepository requestRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public CompanyRequestService(
            CompanyRequestRepository requestRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper,
            CompanyAuditService companyAuditService) {

        this.requestRepository = requestRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.companyAuditService = companyAuditService;
    }

    private User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {
            throw new IllegalStateException("User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user not found"));
    }

    private boolean isAdmin() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private void requireAdmin() {
        if (!isAdmin()) {
            throw new SecurityException(
                    "Only administrators can review requests");
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException(
                    "Could not serialize request data", exception);
        }
    }

    private CompanyRequest getPendingRequest(Long requestId) {
        CompanyRequest request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException(
                    "This request has already been reviewed");
        }

        return request;
    }

    // USER: Submit a new company for approval
    @Transactional
    public CompanyRequest submitCreateRequest(Company company) {
        User requester = getCurrentUser();

        if (company.getId() != null) {
            throw new IllegalArgumentException(
                    "A new company request must not contain an ID");
        }

        company.setOwner(null);
        company.setDeleted(false);

        CompanyRequest request = new CompanyRequest();
        request.setRequestType(RequestType.CREATE);
        request.setStatus(RequestStatus.PENDING);
        request.setRequestedBy(requester);
        request.setRequestData(toJson(company));

        return requestRepository.save(request);
    }

    // USER: Submit an update request
    @Transactional
    public CompanyRequest submitUpdateRequest(
            Long companyId, Company updatedCompany) {

        User requester = getCurrentUser();
        Company existing = companyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Company not found"));

        if (existing.isDeleted()) {
            throw new IllegalStateException(
                    "Deleted companies cannot be updated");
        }

        if (!isAdmin() && !requester.getId()
                .equals(existing.getOwner() == null
                        ? null : existing.getOwner().getId())) {
            throw new SecurityException(
                    "You cannot update another user's company");
        }

        if (updatedCompany.getId() != null
                && !companyId.equals(updatedCompany.getId())) {
            throw new IllegalArgumentException(
                    "Company ID does not match the URL");
        }

        updatedCompany.setId(null);
        updatedCompany.setOwner(null);
        updatedCompany.setDeleted(false);

        CompanyRequest request = new CompanyRequest();
        request.setRequestType(RequestType.UPDATE);
        request.setStatus(RequestStatus.PENDING);
        request.setCompany(existing);
        request.setRequestedBy(requester);
        request.setRequestData(toJson(updatedCompany));

        return requestRepository.save(request);
    }

    // USER: Submit a status change request
    @Transactional
    public CompanyRequest submitStatusChangeRequest(
            Long companyId, String newStatus) {

        User requester = getCurrentUser();
        Company existing = companyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Company not found"));

        if (existing.isDeleted()) {
            throw new IllegalStateException(
                    "Deleted companies cannot be changed");
        }

        if (!isAdmin() && !requester.getId()
                .equals(existing.getOwner() == null
                        ? null : existing.getOwner().getId())) {
            throw new SecurityException(
                    "You cannot change another user's company");
        }

        if (newStatus == null
                || !("ACTIVE".equalsIgnoreCase(newStatus)
                || "INACTIVE".equalsIgnoreCase(newStatus))) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE");
        }

        Company statusData = new Company();
        statusData.setStatus(newStatus.toUpperCase());

        CompanyRequest request = new CompanyRequest();
        request.setRequestType(RequestType.STATUS_CHANGE);
        request.setStatus(RequestStatus.PENDING);
        request.setCompany(existing);
        request.setRequestedBy(requester);
        request.setRequestData(toJson(statusData));

        return requestRepository.save(request);
    }

    // USER: Submit a deletion request
    @Transactional
    public CompanyRequest submitDeleteRequest(Long companyId) {
        User requester = getCurrentUser();
        Company existing = companyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Company not found"));

        if (existing.isDeleted()) {
            throw new IllegalStateException(
                    "Company is already deleted");
        }

        if (!isAdmin() && !requester.getId()
                .equals(existing.getOwner() == null
                        ? null : existing.getOwner().getId())) {
            throw new SecurityException(
                    "You cannot delete another user's company");
        }

        CompanyRequest request = new CompanyRequest();
        request.setRequestType(RequestType.DELETE);
        request.setStatus(RequestStatus.PENDING);
        request.setCompany(existing);
        request.setRequestedBy(requester);
        request.setRequestData("{}");

        return requestRepository.save(request);
    }

    // USER: View their own requests
    @Transactional(readOnly = true)
    public List<CompanyRequest> getMyRequests() {
        User requester = getCurrentUser();

        return requestRepository
                .findByRequestedBy_IdOrderByCreatedAtDesc(requester.getId());
    }

    // ADMIN: View pending requests
    @Transactional(readOnly = true)
    public List<CompanyRequest> getPendingRequests() {
        requireAdmin();

        return requestRepository
                .findByStatusOrderByCreatedAtAsc(RequestStatus.PENDING);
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

    private Map<String, Object> findChanges(
            Map<String, Object> before,
            Map<String, Object> after) {

        Map<String, Object> changes = new LinkedHashMap<>();

        for (String field : after.keySet()) {
            Object oldValue = before.get(field);
            Object newValue = after.get(field);

            if (!Objects.equals(oldValue, newValue)) {
                Map<String, Object> difference = new LinkedHashMap<>();
                difference.put("old", oldValue);
                difference.put("new", newValue);

                changes.put(field, difference);
            }
        }

        return changes;
    }

    private Map<String, Object> createdChanges(Company company) {
        Map<String, Object> changes = new LinkedHashMap<>();

        snapshotCompany(company).forEach((field, value) -> {
            Map<String, Object> difference = new LinkedHashMap<>();
            difference.put("old", null);
            difference.put("new", value);

            changes.put(field, difference);
        });

        return changes;
    }

    private void recordApprovalAudit(
            Company company,
            CompanyRequest request,
            User reviewer,
            String action,
            Map<String, Object> changes) {

        if (changes.isEmpty()) {
            return;
        }

        companyAuditService.record(
                company.getId(),
                action,
                reviewer.getId(),
                request.getRequestedBy().getId(),
                request.getId(),
                toJson(changes)
        );
    }

    // ADMIN: Approve a request and apply its changes
    @Transactional
    public CompanyRequest approveRequest(Long requestId, String remarks) {
        requireAdmin();

        CompanyRequest request = getPendingRequest(requestId);
        User reviewer = getCurrentUser();

        try {
            RequestType type = request.getRequestType();

            switch (type) {
            case CREATE -> approveCreate(request, reviewer);
            case UPDATE -> approveUpdate(request, reviewer);
            case STATUS_CHANGE -> approveStatusChange(request, reviewer);
            case DELETE -> approveDelete(request, reviewer);
        }
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException(
                    "Could not read the submitted request data", exception);
        }

        request.setStatus(RequestStatus.APPROVED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());
        request.setRemarks(remarks);

        return requestRepository.save(request);
    }

    private void approveCreate(
            CompanyRequest request,
            User reviewer) throws JsonProcessingException {

        Company company = objectMapper.readValue(
                request.getRequestData(), Company.class);

        company.setId(null);
        company.setOwner(request.getRequestedBy());
        company.setDeleted(false);

        if (company.getGstin() != null
                && !company.getGstin().isBlank()
                && companyRepository.existsByGstin(company.getGstin())) {
            throw new IllegalArgumentException(
                    "A company with this GSTIN already exists");
        }

        Company savedCompany = companyRepository.save(company);

        recordApprovalAudit(
                savedCompany,
                request,
                reviewer,
                "CREATED",
                createdChanges(savedCompany)
        );
    }

    private Company getCompanyForApproval(CompanyRequest request) {
        Company company = request.getCompany();

        if (company == null) {
            throw new IllegalStateException(
                    "This request has no associated company");
        }

        company = companyRepository.findById(company.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Company not found"));

        if (company.isDeleted()) {
            throw new IllegalStateException(
                    "This company has already been deleted");
        }

        return company;
    }

    private void approveUpdate(
            CompanyRequest request,
            User reviewer) throws JsonProcessingException {

        Company existing = getCompanyForApproval(request);

        Map<String, Object> before = snapshotCompany(existing);

        Company submitted = objectMapper.readValue(
                request.getRequestData(), Company.class);

        if (submitted.getGstin() != null
                && !submitted.getGstin().isBlank()
                && !submitted.getGstin()
                        .equalsIgnoreCase(existing.getGstin())
                && companyRepository.existsByGstin(submitted.getGstin())) {
            throw new IllegalArgumentException(
                    "A company with this GSTIN already exists");
        }

        copyEditableFields(submitted, existing);

        Company savedCompany = companyRepository.save(existing);

        Map<String, Object> after = snapshotCompany(savedCompany);
        Map<String, Object> changes = findChanges(before, after);

        recordApprovalAudit(
                savedCompany,
                request,
                reviewer,
                "UPDATED",
                changes
        );
    }

    private void approveStatusChange(
            CompanyRequest request,
            User reviewer) throws JsonProcessingException {

        Company existing = getCompanyForApproval(request);

        Map<String, Object> before = snapshotCompany(existing);

        Company submitted = objectMapper.readValue(
                request.getRequestData(), Company.class);

        if (submitted.getStatus() == null
                || !("ACTIVE".equalsIgnoreCase(submitted.getStatus())
                || "INACTIVE".equalsIgnoreCase(submitted.getStatus()))) {
            throw new IllegalArgumentException("Invalid requested status");
        }

        existing.setStatus(submitted.getStatus().toUpperCase());

        Company savedCompany = companyRepository.save(existing);

        Map<String, Object> changes = findChanges(
                before,
                snapshotCompany(savedCompany)
        );

        recordApprovalAudit(
                savedCompany,
                request,
                reviewer,
                "STATUS_CHANGED",
                changes
        );
    }

    private void approveDelete(
            CompanyRequest request,
            User reviewer) {

        Company existing = getCompanyForApproval(request);

        Map<String, Object> before = snapshotCompany(existing);

        existing.setDeleted(true);

        Company savedCompany = companyRepository.save(existing);

        Map<String, Object> changes = new LinkedHashMap<>();
        Map<String, Object> deletedChange = new LinkedHashMap<>();

        deletedChange.put("old", false);
        deletedChange.put("new", true);

        changes.put("deleted", deletedChange);

        recordApprovalAudit(
                savedCompany,
                request,
                reviewer,
                "DELETED",
                changes
        );
    }

    private void copyEditableFields(
            Company source, Company target) {

        target.setName(source.getName());
        target.setLegalName(source.getLegalName());
        target.setTradeName(source.getTradeName());
        target.setRegistrationDate(source.getRegistrationDate());
        target.setGstin(source.getGstin());
        target.setPan(source.getPan());
        target.setType(source.getType());
        target.setStatus(source.getStatus());
        target.setAddress(source.getAddress());
        target.setCountry(source.getCountry());
        target.setState(source.getState());
        target.setCity(source.getCity());
        target.setPincode(source.getPincode());
        target.setEmail(source.getEmail());
        target.setPhone(source.getPhone());
        target.setWebsite(source.getWebsite());
    }

    // ADMIN: Reject a request without changing company data
    @Transactional
    public CompanyRequest rejectRequest(Long requestId, String remarks) {
        requireAdmin();

        CompanyRequest request = getPendingRequest(requestId);

        request.setStatus(RequestStatus.REJECTED);
        request.setReviewedBy(getCurrentUser());
        request.setReviewedAt(LocalDateTime.now());
        request.setRemarks(remarks);

        return requestRepository.save(request);
    }
}
