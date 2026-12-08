
package com.company.company_management.service;

import java.time.LocalDateTime;
import java.util.List;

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

    private final CompanyRequestRepository requestRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public CompanyRequestService(
            CompanyRequestRepository requestRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper) {
        this.requestRepository = requestRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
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

    // ADMIN: Approve a request and apply its changes
    @Transactional
    public CompanyRequest approveRequest(Long requestId, String remarks) {
        requireAdmin();

        CompanyRequest request = getPendingRequest(requestId);
        User reviewer = getCurrentUser();

        try {
            RequestType type = request.getRequestType();

            switch (type) {
                case CREATE -> approveCreate(request);

                case UPDATE -> approveUpdate(request);

                case STATUS_CHANGE -> approveStatusChange(request);

                case DELETE -> approveDelete(request);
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

    private void approveCreate(CompanyRequest request)
            throws JsonProcessingException {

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

        companyRepository.save(company);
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

    private void approveUpdate(CompanyRequest request)
            throws JsonProcessingException {

        Company existing = getCompanyForApproval(request);
        Company submitted = objectMapper.readValue(
                request.getRequestData(), Company.class);

        if (submitted.getGstin() != null
                && !submitted.getGstin().isBlank()
                && !submitted.getGstin().equalsIgnoreCase(existing.getGstin())
                && companyRepository.existsByGstin(submitted.getGstin())) {
            throw new IllegalArgumentException(
                    "A company with this GSTIN already exists");
        }

        copyEditableFields(submitted, existing);
        companyRepository.save(existing);
    }

    private void approveStatusChange(CompanyRequest request)
            throws JsonProcessingException {

        Company existing = getCompanyForApproval(request);
        Company submitted = objectMapper.readValue(
                request.getRequestData(), Company.class);

        if (submitted.getStatus() == null
                || !("ACTIVE".equalsIgnoreCase(submitted.getStatus())
                || "INACTIVE".equalsIgnoreCase(submitted.getStatus()))) {
            throw new IllegalArgumentException("Invalid requested status");
        }

        existing.setStatus(submitted.getStatus().toUpperCase());
        companyRepository.save(existing);
    }

    private void approveDelete(CompanyRequest request) {
        Company existing = getCompanyForApproval(request);
        existing.setDeleted(true);
        companyRepository.save(existing);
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
