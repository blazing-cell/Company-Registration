
package com.company.company_management.dto;

import java.util.Set;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private boolean enabled;
    private Set<String> roles;

    public UserResponse(
            Long id,
            String name,
            String email,
            boolean enabled,
            Set<String> roles) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.enabled = enabled;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
