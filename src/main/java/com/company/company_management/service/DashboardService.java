
package com.company.company_management.service;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.company.company_management.entity.Company;
import com.company.company_management.entity.User;
import com.company.company_management.exception.ResourceNotFoundException;
import com.company.company_management.repository.CompanyRepository;
import com.company.company_management.repository.UserRepository;

@Service
public class DashboardService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public DashboardService(
            CompanyRepository companyRepository,
            UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> getDashboardSummary() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You must be logged in.");
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        long total;
        long active;
        long inactive;
        List<Company> recentCompanies;

        if (isAdmin) {
            total = companyRepository.countByDeletedFalse();

            active = companyRepository
                    .countByDeletedFalseAndStatus("ACTIVE");

            inactive = companyRepository
                    .countByDeletedFalseAndStatus("INACTIVE");

            recentCompanies = companyRepository
                    .findTop5ByDeletedFalseOrderByCreatedAtDesc();

        } else {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Authenticated user not found."));

            Long userId = user.getId();

            total = companyRepository
                    .countByOwner_IdAndDeletedFalse(userId);

            active = companyRepository
                    .countByOwner_IdAndDeletedFalseAndStatus(
                            userId, "ACTIVE");

            inactive = companyRepository
                    .countByOwner_IdAndDeletedFalseAndStatus(
                            userId, "INACTIVE");

            recentCompanies = companyRepository
                    .findTop5ByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(
                            userId);
        }

        return Map.of(
                "totalCompanies", total,
                "activeCompanies", active,
                "inactiveCompanies", inactive,
                "recentCompanies", recentCompanies
        );
    }
}
