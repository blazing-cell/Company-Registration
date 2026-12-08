
package com.company.company_management.dto;

import java.util.Set;

public class LoginResponse {

    private String message;
    private String token;
    private String tokenType;
    private Long id;
    private String name;
    private String email;
    private Set<String> roles;

    public LoginResponse(
            String message,
            String token,
            String tokenType,
            Long id,
            String name,
            String email,
            Set<String> roles) {
        this.message = message;
        this.token = token;
        this.tokenType = tokenType;
        this.id = id;
        this.name = name;
        this.email = email;
        this.roles = roles;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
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

    public Set<String> getRoles() {
        return roles;
    }
}
