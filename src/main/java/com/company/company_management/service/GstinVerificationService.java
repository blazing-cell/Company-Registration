
package com.company.company_management.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;

@Service
public class GstinVerificationService {

    private final RestClient restClient;

    public GstinVerificationService(
            @Value("${gstin.api.url}") String apiUrl,
            @Value("${gstin.api.key}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("X-API-Key", apiKey)
                .build();
    }

    public Map<String, Object> verifyGstin(String gstin) {

        if (gstin == null || gstin.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "GSTIN is required");
        }

        String normalizedGstin = gstin.trim().toUpperCase(Locale.ROOT);

        String gstinPattern =
                "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";

        if (!normalizedGstin.matches(gstinPattern)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid GSTIN format");
        }

        try {
            Map<String, Object> response = restClient.get()
                    .uri("/{gstin}", normalizedGstin)
                    .retrieve()
                    .body(Map.class);

            if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "GST provider returned an empty response");
            }

            if (!Boolean.TRUE.equals(response.get("success"))) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "GSTIN verification failed");
            }

            return response;

        } catch (ResponseStatusException ex) {
            throw ex;

        } catch (RestClientResponseException ex) {

            HttpStatus status = ex.getStatusCode().value() == 422
                    ? HttpStatus.UNPROCESSABLE_ENTITY
                    : HttpStatus.BAD_GATEWAY;

            throw new ResponseStatusException(
                    status,
                    "GST provider returned HTTP "
                            + ex.getStatusCode().value());

        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to connect to the GST verification provider");
        }
    }
}
