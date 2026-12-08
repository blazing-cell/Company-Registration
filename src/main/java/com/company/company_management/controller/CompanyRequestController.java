
package com.company.company_management.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.company.company_management.entity.Company;
import com.company.company_management.entity.CompanyRequest;
import com.company.company_management.service.CompanyRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/company-requests")
public class CompanyRequestController {

    private final CompanyRequestService requestService;

    public CompanyRequestController(
            CompanyRequestService requestService) {
        this.requestService = requestService;
    }

    // USER: Submit a new company request
    @PostMapping("/create")
    public ResponseEntity<CompanyRequest> submitCreateRequest(
            @Valid @RequestBody Company company) {

        CompanyRequest request =
                requestService.submitCreateRequest(company);

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }

    // USER: Submit an update request
    @PutMapping("/{companyId}/update")
    public ResponseEntity<CompanyRequest> submitUpdateRequest(
            @PathVariable Long companyId,
            @Valid @RequestBody Company company) {

        CompanyRequest request =
                requestService.submitUpdateRequest(companyId, company);

        return ResponseEntity.ok(request);
    }

    // USER: Submit a status change request
    @PatchMapping("/{companyId}/status")
    public ResponseEntity<CompanyRequest> submitStatusChangeRequest(
            @PathVariable Long companyId,
            @RequestBody Map<String, String> body) {

        CompanyRequest request =
                requestService.submitStatusChangeRequest(
                        companyId, body.get("status"));

        return ResponseEntity.ok(request);
    }

    // USER: Submit a deletion request
    @PostMapping("/{companyId}/delete")
    public ResponseEntity<CompanyRequest> submitDeleteRequest(
            @PathVariable Long companyId) {

        CompanyRequest request =
                requestService.submitDeleteRequest(companyId);

        return ResponseEntity.ok(request);
    }

    // USER: View their own requests
    @GetMapping("/my")
    public ResponseEntity<List<CompanyRequest>> getMyRequests() {
        return ResponseEntity.ok(requestService.getMyRequests());
    }

    // ADMIN: View pending requests
    @GetMapping("/pending")
    public ResponseEntity<List<CompanyRequest>> getPendingRequests() {
        return ResponseEntity.ok(requestService.getPendingRequests());
    }

    // ADMIN: Approve a request
    @PutMapping("/{requestId}/approve")
    public ResponseEntity<CompanyRequest> approveRequest(
            @PathVariable Long requestId,
            @RequestBody(required = false) Map<String, String> body) {

        String remarks = body == null ? null : body.get("remarks");

        return ResponseEntity.ok(
                requestService.approveRequest(requestId, remarks));
    }

    // ADMIN: Reject a request
    @PutMapping("/{requestId}/reject")
    public ResponseEntity<CompanyRequest> rejectRequest(
            @PathVariable Long requestId,
            @RequestBody(required = false) Map<String, String> body) {

        String remarks = body == null ? null : body.get("remarks");

        return ResponseEntity.ok(
                requestService.rejectRequest(requestId, remarks));
    }
}
