
package com.company.company_management.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class GstinVerificationService {

    private final RestClient restClient;
    private final String apiKey;

    public GstinVerificationService(
            @Value("${gstin.api.url}") String apiUrl,
            @Value("${gstin.api.key}") String apiKey) {

        this.apiKey = apiKey;

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .build();
    }

    public Map<String, Object> verifyGstin(String gstin) {

        if (gstin == null || !gstin.matches(
                "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")) {
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(400),
                    "Invalid GSTIN format");
        }

        try {
            Map<String, Object> response = restClient.get()
                    .uri("/v1/gstin/{gstin}", gstin)
                    .header("x-api-key", apiKey)
                    .retrieve()
                    .body(Map.class);

            if (response == null ||
                    !Boolean.TRUE.equals(response.get("success"))) {
                throw new ResponseStatusException(
                        HttpStatusCode.valueOf(422),
                        "GSTIN verification failed");
            }

            return response;

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(502),
                    "GST verification service is unavailable");
        }
    }
}
