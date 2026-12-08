
package com.company.company_management.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.company.company_management.dto.CityResponse;
import com.company.company_management.dto.CountryResponse;
import com.company.company_management.dto.StateResponse;
import com.company.company_management.service.LocationService;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    // Get all countries
    @GetMapping("/countries")
    public List<CountryResponse> getCountries() {
        return locationService.getCountries();
    }

    // Get states belonging to a country
    @GetMapping("/countries/{countryIso2}/states")
    public List<StateResponse> getStates(
            @PathVariable String countryIso2) {

        return locationService.getStates(countryIso2);
    }

    // Get cities belonging to a state
    @GetMapping("/countries/{countryIso2}/states/{stateIso2}/cities")
    public List<CityResponse> getCities(
            @PathVariable String countryIso2,
            @PathVariable String stateIso2,
            @RequestParam(required = false) String search) {

        List<CityResponse> cities =
                locationService.getCities(countryIso2, stateIso2);

        if (search == null || search.isBlank()) {
            return cities;
        }

        String searchText = search.trim().toLowerCase();

        return cities.stream()
                .filter(city -> city.name() != null
                        && city.name().toLowerCase().contains(searchText))
                .toList();
    }
}
