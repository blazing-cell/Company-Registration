
package com.company.company_management.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.company.company_management.dto.InvitationValidationRequest;
import com.company.company_management.dto.PasswordSetupRequest;
import com.company.company_management.service.PasswordSetupService;

@RestController
@RequestMapping("/api/auth")
public class PasswordSetupController {

    private final PasswordSetupService passwordSetupService;

    public PasswordSetupController(
            PasswordSetupService passwordSetupService) {
        this.passwordSetupService = passwordSetupService;
    }

    @PostMapping("/invitation/validate")
    public ResponseEntity<Map<String, String>> validateInvitation(
            @RequestBody InvitationValidationRequest request) {

        passwordSetupService.validateInvitation(request.getToken());

        return ResponseEntity.ok(
                Map.of("message", "Invitation is valid"));
    }

    @PostMapping("/password-setup")
    public ResponseEntity<Map<String, String>> setPassword(
            @RequestBody PasswordSetupRequest request) {

        passwordSetupService.setPassword(
                request.getToken(),
                request.getPassword());

        return ResponseEntity.ok(
                Map.of("message", "Password set successfully"));
    }
}
