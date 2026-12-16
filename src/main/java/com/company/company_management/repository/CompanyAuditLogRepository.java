package com.company.company_management.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.company.company_management.entity.CompanyAuditLog;

public interface CompanyAuditLogRepository
        extends JpaRepository<CompanyAuditLog, Long> {

    Page<CompanyAuditLog> findByCompanyIdOrderByChangedAtDescIdDesc(
            Long companyId,
            Pageable pageable
    );
}