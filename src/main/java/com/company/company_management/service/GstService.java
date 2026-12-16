
package com.company.company_management.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.company.company_management.dto.GstApiResponse;
import com.company.company_management.dto.GstDetailsResponse;

@Service
public class GstService {

    private final GstProvider gstProvider;

    private static final DateTimeFormatter GST_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");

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
            throw new IllegalArgumentException(
                    "Invalid GSTIN format");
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

        String pan = data.pan();

        if (pan == null || pan.isBlank()) {
            String actualGstin = data.gstin();

            pan = actualGstin != null && actualGstin.length() == 15
                    ? actualGstin.substring(2, 12)
                    : null;
        }

        LocalDate registrationDate = parseRegistrationDate(
                data.registrationDate());

        String companyType = mapCompanyType(data.constitution());

        return new GstDetailsResponse(
                data.gstin(),
                data.legalName(),
                data.tradeName(),
                pan,
                data.status(),
                registrationDate,
                companyType,
                data.address(),
                "India",
                data.state(),
                data.district(),
                data.pincode()
        );
    }

    private LocalDate parseRegistrationDate(String date) {

        if (date == null || date.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(date, GST_DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalStateException(
                    "GST provider returned an invalid registration date",
                    ex);
        }
    }
    private String mapCompanyType(String constitution) {

        if (constitution == null) {
            return null;
        }

        String value = constitution.toLowerCase(Locale.ROOT);

        if (value.contains("private limited")
                || value.contains("public limited")
                || value.contains("company")) {
            return "Pvt Ltd";
        }

        if (value.contains("limited liability partnership")) {
            return "LLP";
        }

        if (value.contains("proprietorship")) {
            return "Proprietorship";
        }

        if (value.contains("partnership")) {
            return "Partnership";
        }

        return null;
    }
}
