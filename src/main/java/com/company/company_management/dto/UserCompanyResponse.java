
package com.company.company_management.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.company.company_management.entity.User;

public class UserCompanyResponse {

    private Long id;
    private String name;
    private String legalName;
    private String tradeName;
    private String gstin;
    private String pan;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String country;
    private String pincode;
    private String website;
    private String type;
    private String status;
    private OwnerResponse owner;
    private LocalDate registrationDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UserCompanyResponse(
            Long id,
            String name,
            String legalName,
            String tradeName,
            String gstin,
            String pan,
            String email,
            String phone,
            String address,
            String city,
            String state,
            String country,
            String pincode,
            String website,
            String type,
            String status,
            User user,
            LocalDate registrationDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.name = name;
        this.legalName = legalName;
        this.tradeName = tradeName;
        this.gstin = gstin;
        this.pan = pan;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.state = state;
        this.country = country;
        this.pincode = pincode;
        this.website = website;
        this.type = type;
        this.status = status;

        this.owner = user == null
                ? null
                : new OwnerResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail()
                );

        this.registrationDate = registrationDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLegalName() {
        return legalName;
    }

    public String getTradeName() {
        return tradeName;
    }

    public String getGstin() {
        return gstin;
    }

    public String getPan() {
        return pan;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getCountry() {
        return country;
    }

    public String getPincode() {
        return pincode;
    }

    public String getWebsite() {
        return website;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public OwnerResponse getOwner() {
        return owner;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public static class OwnerResponse {

        private Long id;
        private String name;
        private String email;

        public OwnerResponse(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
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
    }
}
