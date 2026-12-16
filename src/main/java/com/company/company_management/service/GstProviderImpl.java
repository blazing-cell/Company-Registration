
package com.company.company_management.service;

import com.company.company_management.dto.GstApiResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GstProviderImpl implements GstProvider {

    private final RestClient restClient;
    private final String baseUrl;

    public GstProviderImpl(
            RestClient.Builder restClientBuilder,
            @Value("${gstin.api.url}") String baseUrl,
            @Value("${gstin.api.key}") String apiKey) {

        this.baseUrl = baseUrl;
        this.restClient = restClientBuilder
                .defaultHeader("X-API-Key", apiKey)
                .build();
    }

    @Override
    public GstApiResponse fetchDetails(String gstin) {

        GstApiResponse response = restClient.get()
                .uri(baseUrl + "/{gstin}", gstin)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(GstApiResponse.class);

        if (response == null || !response.success()) {
            throw new IllegalStateException(
                    "GST verification failed. Check the GSTIN and API response.");
        }

        return response;
    }
}
