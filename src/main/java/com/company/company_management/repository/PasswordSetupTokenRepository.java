package com.company.company_management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.company_management.entity.PasswordSetupToken;

public interface PasswordSetupTokenRepository
        extends JpaRepository<PasswordSetupToken, Long> {

    Optional<PasswordSetupToken> findByTokenHash(String tokenHash);

    void deleteByUser_Id(Long userId);
}