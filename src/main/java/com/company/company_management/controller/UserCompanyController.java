
package com.company.company_management.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.company_management.dto.UserCompanyResponse;
import com.company.company_management.entity.User;
import com.company.company_management.repository.CompanyRepository;
import com.company.company_management.repository.UserRepository;

@RestController
@RequestMapping("/api/user/companies")
@PreAuthorize("hasRole('USER')")
public class UserCompanyController {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public UserCompanyController(
            CompanyRepository companyRepository,
            UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }


@GetMapping
public List<UserCompanyResponse> getMyCompanies(
        Authentication authentication) {

    User user = userRepository.findByEmail(authentication.getName())
            .orElseThrow(() ->
                    new IllegalStateException("Authenticated user not found"));

    return companyRepository
            .findByOwner_IdAndDeletedFalse(user.getId())
            .stream()
            .map(company -> new UserCompanyResponse(
                    company.getId(),
                    company.getName(),
                    company.getLegalName(),
                    company.getTradeName(),
                    company.getGstin(),
                    company.getPan(),
                    company.getEmail(),
                    company.getPhone(),
                    company.getAddress(),
                    company.getCity(),
                    company.getState(),
                    company.getCountry(),
                    company.getPincode(),
                    company.getWebsite(),
                    company.getType(),
                    company.getStatus(),
                    company.getOwner(),
                    company.getRegistrationDate(),
                    company.getCreatedAt(),
                    company.getUpdatedAt()                
            ))
            .toList();
}

    
}
