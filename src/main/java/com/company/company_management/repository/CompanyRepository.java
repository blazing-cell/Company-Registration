
package com.company.company_management.repository;


import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.company.company_management.entity.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    boolean existsByGstin(String gstin);
    List<Company> findByDeletedFalse();
    Page<Company> findByDeletedFalse(Pageable pageable);
    Page<Company> findByDeletedFalseAndNameContainingIgnoreCase(
            String name, Pageable pageable);

    Page<Company> findByDeletedFalseAndStatus(
            String status, Pageable pageable);

    Page<Company> findByDeletedFalseAndType(
            String type, Pageable pageable);

    @Query("""
    	    SELECT c FROM Company c
    	    WHERE c.deleted = false
    	    AND (:search IS NULL OR :search = ''
    	         OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
    	         OR LOWER(c.gstin) LIKE LOWER(CONCAT('%', :search, '%'))
    	         OR LOWER(c.pan) LIKE LOWER(CONCAT('%', :search, '%')))
    	    AND (:state IS NULL OR :state = ''
    	         OR LOWER(c.state) = LOWER(:state))
    	    AND (:status IS NULL OR :status = ''
    	         OR UPPER(c.status) = UPPER(:status))
    	    AND (:type IS NULL OR :type = ''
    	         OR LOWER(c.type) = LOWER(:type))
    	    """)
    	Page<Company> searchCompanies(
    	        @Param("search") String search,
    	        @Param("state") String state,
    	        @Param("status") String status,
    	        @Param("type") String type,
    	        Pageable pageable);
long countByDeletedFalse();

long countByDeletedFalseAndStatus(String status);

List<Company> findTop5ByDeletedFalseOrderByCreatedAtDesc();
long countByOwner_IdAndDeletedFalse(Long ownerId);

List<Company> findTop5ByOwner_IdAndDeletedFalseOrderByCreatedAtDesc(Long ownerId);
List<Company> findByOwner_IdAndDeletedFalse(Long ownerId);

Page<Company> findByOwner_IdAndDeletedFalse(
        Long ownerId, Pageable pageable);
@Query("""
	    SELECT c FROM Company c
	    WHERE c.deleted = false
	      AND c.owner.id = :ownerId
	      AND (:search IS NULL OR :search = ''
	           OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
	           OR LOWER(c.gstin) LIKE LOWER(CONCAT('%', :search, '%'))
	           OR LOWER(c.pan) LIKE LOWER(CONCAT('%', :search, '%')))
	      AND (:state IS NULL OR :state = ''
	           OR LOWER(c.state) = LOWER(:state))
	      AND (:status IS NULL OR :status = ''
	           OR UPPER(c.status) = UPPER(:status))
	      AND (:type IS NULL OR :type = ''
	           OR LOWER(c.type) = LOWER(:type))
	    """)
	Page<Company> searchCompaniesByOwner(
	        @Param("ownerId") Long ownerId,
	        @Param("search") String search,
	        @Param("state") String state,
	        @Param("status") String status,
	        @Param("type") String type,
	        Pageable pageable);
long countByOwner_IdAndDeletedFalseAndStatus(
        Long ownerId, String status);
}

