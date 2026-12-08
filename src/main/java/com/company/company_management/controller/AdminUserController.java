
package com.company.company_management.controller;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.company.company_management.dto.AdminCreateUserRequest;
import com.company.company_management.dto.RoleUpdateRequest;
import com.company.company_management.dto.UserResponse;
import com.company.company_management.service.AdminUserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }



@PostMapping
public ResponseEntity<UserResponse> createUser(
        @Valid @RequestBody AdminCreateUserRequest request) {

    UserResponse response = adminUserService.createUser(request);

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
}

@GetMapping
public ResponseEntity<Page<UserResponse>> getAllUsers(
        @PageableDefault(size = 5, sort = "id") Pageable pageable) {
    return ResponseEntity.ok(adminUserService.getAllUsers(pageable));
}

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {

        Boolean enabled = request.get("enabled");

        if (enabled == null) {
            throw new IllegalArgumentException(
                    "The enabled field is required");
        }

        UserResponse response =
                adminUserService.updateUserStatus(id, enabled);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<?> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleUpdateRequest request) {

        UserResponse response = adminUserService.updateUserRole(
                id, request.getRoleName());

        return ResponseEntity.ok(response);
    }
   
}
