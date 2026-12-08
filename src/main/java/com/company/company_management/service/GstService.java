
package com.company.company_management.service;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.company.company_management.dto.GstApiResponse;
import com.company.company_management.dto.GstDetailsResponse;

@Service
public class GstService {

    private final GstProvider gstProvider;

    public GstService(GstProvider gstProvider) {
        this.gstProvider = gstProvider;
    }

    public GstDetailsResponse fetchDetails(String gstin) {

        if (gstin == null || gstin.isBlank()) {
            throw new IllegalArgumentException("GSTIN is required");
        }

        String normalizedGstin =
                gstin.trim().toUpperCase(Locale.ROOT);

        String gstinPattern =
                "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";

        if (!normalizedGstin.matches(gstinPattern)) {
            throw new IllegalArgumentException("Invalid GSTIN format");
        }

        GstApiResponse response =
                gstProvider.fetchDetails(normalizedGstin);

        return mapGstDetails(response);
    }

    private GstDetailsResponse mapGstDetails(
            GstApiResponse response) {

        if (response == null || response.data() == null) {
            throw new IllegalStateException(
                    "GST provider returned no data");
        }

        GstApiResponse.GstApiData data = response.data();

        String actualGstin = data.gstin();

        String pan = actualGstin != null
                && actualGstin.length() == 15
                ? actualGstin.substring(2, 12)
                : null;

        String state = data.addressDetails() != null
                ? data.addressDetails().state()
                : null;

        String pincode = data.pincode() != null
                ? data.pincode()
                : data.addressDetails() != null
                    ? data.addressDetails().pincode()
                    : null;

        LocalDate registrationDate =
                data.registrationDate() != null
                && !data.registrationDate().isBlank()
                ? LocalDate.parse(data.registrationDate())
                : null;

        return new GstDetailsResponse(
                actualGstin,
                data.legalName(),
                data.tradeName(),
                pan,
                data.status(),
                registrationDate,
                data.taxpayerType(),
                data.address(),
                "India",
                state,
                data.city(),
                pincode
        );
    }
}
