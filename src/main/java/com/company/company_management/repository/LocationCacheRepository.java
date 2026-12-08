
package com.company.company_management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.company_management.entity.LocationCache;

public interface LocationCacheRepository
        extends JpaRepository<LocationCache, Long> {

    Optional<LocationCache> findByCacheKey(String cacheKey);
}
