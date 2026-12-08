
package com.company.company_management.service;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.company.company_management.dto.CityResponse;
import com.company.company_management.dto.CountryResponse;
import com.company.company_management.dto.StateResponse;
import com.company.company_management.entity.LocationCache;
import com.company.company_management.repository.LocationCacheRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class LocationService {

    private final RestClient restClient;
    private final LocationCacheRepository cacheRepository;
    private final ObjectMapper objectMapper;

    public LocationService(
            @Value("${csc.api.base-url}") String baseUrl,
            @Value("${csc.api.key}") String apiKey,
            LocationCacheRepository cacheRepository,
            ObjectMapper objectMapper) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-CSCAPI-KEY", apiKey)
                .build();

        this.cacheRepository = cacheRepository;
        this.objectMapper = objectMapper;
    }

    public List<CountryResponse> getCountries() {
        String key = "COUNTRIES";

        List<CountryResponse> cached =
                readCache(key, new TypeReference<List<CountryResponse>>() {});

        if (cached != null) {
            return cached;
        }

        try {
            List<CountryResponse> countries = restClient.get()
                    .uri("/countries")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CountryResponse>>() {});

            if (countries == null) {
                countries = List.of();
            }

            saveCache(key, countries);
            return countries;

        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Unable to load countries. Please enter the location manually.",
                    ex);
        }
    }

    public List<StateResponse> getStates(String countryIso2) {
        String countryCode = normalize(countryIso2);
        String key = "STATES:" + countryCode;

        List<StateResponse> cached =
                readCache(key, new TypeReference<List<StateResponse>>() {});

        if (cached != null) {
            return cached;
        }

        try {
            List<StateResponse> states = restClient.get()
                    .uri("/countries/{countryCode}/states", countryCode)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<StateResponse>>() {});

            if (states == null) {
                states = List.of();
            }

            saveCache(key, states);
            return states;

        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Unable to load states for " + countryCode
                            + ". Please enter the location manually.",
                    ex);
        }
    }

    public List<CityResponse> getCities(
            String countryIso2, String stateIso2) {

        String countryCode = normalize(countryIso2);
        String stateCode = normalize(stateIso2);
        String key = "CITIES:" + countryCode + ":" + stateCode;

        List<CityResponse> cached =
                readCache(key, new TypeReference<List<CityResponse>>() {});

        if (cached != null) {
            return cached;
        }

        try {
            List<CityResponse> cities = restClient.get()
                    .uri(
                            "/countries/{countryCode}/states/{stateCode}/cities",
                            countryCode,
                            stateCode)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CityResponse>>() {});

            if (cities == null) {
                cities = List.of();
            }

            List<CityResponse> enrichedCities = cities.stream()
                    .map(city -> new CityResponse(
                            city.id(),
                            city.name(),
                            stateCode,
                            countryCode))
                    .toList();

            saveCache(key, enrichedCities);
            return enrichedCities;

        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Unable to load cities for " + stateCode
                            + ". Please enter the location manually.",
                    ex);
        }
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Country and state codes must not be empty.");
        }

        return value.trim().toUpperCase(Locale.ROOT);
    }

    private <T> T readCache(String key, TypeReference<T> type) {
        return cacheRepository.findByCacheKey(key)
                .map(entry -> {
                    try {
                        return objectMapper.readValue(
                                entry.getResponseData(), type);
                    } catch (JsonProcessingException ex) {
                        throw new IllegalStateException(
                                "Cached location data is invalid for " + key,
                                ex);
                    }
                })
                .orElse(null);
    }

    private void saveCache(String key, Object data) {
        try {
            String json = objectMapper.writeValueAsString(data);

            LocationCache entry = new LocationCache(key, json);
            cacheRepository.save(entry);

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Unable to serialize location data for " + key,
                    ex);
        }
    }
}
