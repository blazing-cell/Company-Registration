
package com.company.company_management.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "location_cache",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_location_cache_key",
            columnNames = "cache_key"
        )
    }
)
public class LocationCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cache_key", nullable = false, length = 255)
    private String cacheKey;

    @Column(name = "response_data", nullable = false, columnDefinition = "LONGTEXT")
    private String responseData;

    @Column(
    	    name = "cached_at",
    	    nullable = false,
    	    columnDefinition = "DATETIME"
    	)
    	private LocalDateTime cachedAt;

    public LocationCache() {
    }

    public LocationCache(String cacheKey, String responseData) {
        this.cacheKey = cacheKey;
        this.responseData = responseData;
    }

    @PrePersist
    protected void onCreate() {
        if (cachedAt == null) {
            cachedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getCacheKey() {
        return cacheKey;
    }

    public void setCacheKey(String cacheKey) {
        this.cacheKey = cacheKey;
    }

    public String getResponseData() {
        return responseData;
    }

    public void setResponseData(String responseData) {
        this.responseData = responseData;
    }

    public LocalDateTime getCachedAt() {
        return cachedAt;
    }
}
