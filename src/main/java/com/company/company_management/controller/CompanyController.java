
package com.company.company_management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.RequestParam;
import com.company.company_management.entity.Company;
import com.company.company_management.service.CompanyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    public Company createCompany(@Valid @RequestBody Company company) {
        return companyService.createCompany(company);
    }
    @GetMapping
    public List<Company> getAllCompanies() {
        return companyService.getAllCompanies();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
    companyService.deleteCompany(id);
    return ResponseEntity.noContent().build();
    }

    @GetMapping("/page")
    public Page<Company> getCompanies(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    if (page < 0 || size < 1 || size > 50) {
        throw new IllegalArgumentException(
                "Page must be non-negative and size must be between 1 and 50.");
    }

    return companyService.getCompanies(PageRequest.of(page, size));
    }
    @GetMapping("/search")
    public Page<Company> searchCompanies(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 50.");
        }

        return companyService.searchCompanies(
                search,
                state,
                status,
                type,
                PageRequest.of(page, size));
    }
    @PutMapping("/{id}")
    public Company updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody Company company) {

        return companyService.updateCompany(id, company);
    }
    @GetMapping("/{id}")
    public Company getCompanyById(@PathVariable Long id) {
        return companyService.getCompanyById(id);
    }
    @PatchMapping("/{companyId}/assign-user")
    public ResponseEntity<?> assignUser(
            @PathVariable Long companyId,
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                companyService.assignUser(companyId, userId)
        );
    }
    @GetMapping("/{id}/history")
    public ResponseEntity<?> getCompanyHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 50.");
        }

        return ResponseEntity.ok(
                companyService.getCompanyHistory(id, page, size)
        );
    }
}
