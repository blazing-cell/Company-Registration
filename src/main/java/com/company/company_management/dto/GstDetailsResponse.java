
package com.company.company_management.dto;

import java.time.LocalDate;

public record GstDetailsResponse(
        String gstin,
        String legalName,
        String tradeName,
        String pan,
        String status,
        LocalDate registrationDate,
        String type,
        String address,
        String country,
        String state,
        String city,
        String pincode
) {
}
