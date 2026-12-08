
package com.company.company_management.controller;

import com.company.company_management.service.GstinVerificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/gstin")
public class GstinVerificationController {

    private final GstinVerificationService gstinVerificationService;

    public GstinVerificationController(
            GstinVerificationService gstinVerificationService) {
        this.gstinVerificationService = gstinVerificationService;
    }

    @GetMapping("/{gstin}")
    public Map<String, Object> verifyGstin(
            @PathVariable String gstin) {
        return gstinVerificationService.verifyGstin(gstin);
    }
}
