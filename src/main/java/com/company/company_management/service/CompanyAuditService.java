
package com.company.company_management.service;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.company.company_management.entity.CompanyAuditLog;
import com.company.company_management.repository.CompanyAuditLogRepository;

@Service
public class CompanyAuditService {

    private final CompanyAuditLogRepository auditLogRepository;

    public CompanyAuditService(
            CompanyAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(
            Long companyId,
            String action,
            Long actorUserId,
            Long requestedByUserId,
            Long requestId,
            String changes) {

        if (companyId == null) {
            throw new IllegalArgumentException(
                    "Company ID is required for an audit record.");
        }

        if (actorUserId == null) {
            throw new IllegalArgumentException(
                    "Actor user ID is required for an audit record.");
        }

        CompanyAuditLog auditLog = new CompanyAuditLog();

        auditLog.setCompanyId(companyId);
        auditLog.setAction(action);
        auditLog.setActorUserId(actorUserId);
        auditLog.setRequestedByUserId(requestedByUserId);
        auditLog.setRequestId(requestId);
        auditLog.setChanges(changes);

        auditLogRepository.save(auditLog);
    }
    public Page<CompanyAuditLog> getCompanyHistory(
            Long companyId,
            Pageable pageable) {

        return auditLogRepository
                .findByCompanyIdOrderByChangedAtDescIdDesc(
                        companyId, pageable);
    }
}
