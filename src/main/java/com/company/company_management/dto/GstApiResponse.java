
package com.company.company_management.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GstApiResponse(
        boolean success,
        String gstin,
        GstApiData data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GstApiData(
            String gstin,

            @JsonProperty("legal_name")
            String legalName,

            @JsonProperty("trade_name")
            String tradeName,

            String status,

            @JsonProperty("taxpayer_type")
            String taxpayerType,

            @JsonProperty("registration_date")
            String registrationDate,

            String address,
            String city,
            String pincode,

            @JsonProperty("address_details")
            AddressDetails addressDetails
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AddressDetails(
            String state,
            String pincode,
            String floor,
            String street
    ) {
    }
}
