
package com.company.company_management.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.company.company_management.dto.GstDetailsResponse;
import com.company.company_management.service.GstService;

@RestController
@RequestMapping("/api/gst")
public class GstController {

    private final GstService gstService;

    public GstController(GstService gstService) {
        this.gstService = gstService;
    }

    @GetMapping("/lookup")
    public GstDetailsResponse fetchDetails(
            @RequestParam String gstin) {

        return gstService.fetchDetails(gstin);
    }
}
