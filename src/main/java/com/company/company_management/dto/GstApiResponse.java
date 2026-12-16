
package com.company.company_management.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GstApiResponse(
        boolean success,
        GstApiData data
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GstApiData(

            @JsonProperty("gstin")
            String gstin,

            @JsonProperty("legal_name")
            String legalName,

            @JsonProperty("trade_name")
            String tradeName,

            @JsonProperty("pan")
            String pan,

            @JsonProperty("status")
            String status,

            @JsonProperty("registration_date")
            String registrationDate,

            @JsonProperty("taxpayer_type")
            String taxpayerType,

            @JsonProperty("constitution")
            String constitution,

            @JsonProperty("address")
            String address,

            @JsonProperty("state")
            String state,

            @JsonProperty("district")
            String district,

            @JsonProperty("pincode")
            String pincode
    ) {
    }
}
