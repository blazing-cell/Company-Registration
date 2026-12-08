
package com.company.company_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.company_management.entity.CompanyRequest;
import com.company.company_management.entity.CompanyRequest.RequestStatus;

public interface CompanyRequestRepository
        extends JpaRepository<CompanyRequest, Long> {

    List<CompanyRequest> findByStatusOrderByCreatedAtAsc(
            RequestStatus status);

    List<CompanyRequest> findByRequestedBy_IdOrderByCreatedAtDesc(
            Long userId);

    List<CompanyRequest> findByRequestedBy_IdAndStatusOrderByCreatedAtDesc(
            Long userId,
            RequestStatus status);
}
