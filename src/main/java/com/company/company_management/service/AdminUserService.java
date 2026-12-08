
package com.company.company_management.service;

import java.util.HashSet;
import java.util.List;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.company_management.dto.AdminCreateUserRequest;
import com.company.company_management.dto.UserResponse;
import com.company.company_management.entity.Role;
import com.company.company_management.entity.User;
import com.company.company_management.repository.PasswordSetupTokenRepository;
import com.company.company_management.repository.RoleRepository;
import com.company.company_management.repository.UserRepository;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordSetupService passwordSetupService;
    private final PasswordSetupTokenRepository tokenRepository;

    public AdminUserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            PasswordSetupService passwordSetupService,
            PasswordSetupTokenRepository tokenRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.passwordSetupService = passwordSetupService;
        this.tokenRepository = tokenRepository;
    }
    @Transactional
    public UserResponse createUser(AdminCreateUserRequest request) {

        String name = request.getName().trim();
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException(
                        "USER role has not been initialized"));

        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // Generate a random placeholder password.
        // The user will choose their actual password through the invitation.
        user.setPassword(passwordEncoder.encode(
                UUID.randomUUID().toString()));

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        // Prevent login until password setup is completed.
        user.setEnabled(false);

        User savedUser = userRepository.save(user);

        String rawToken =
                passwordSetupService.createInvitation(savedUser);

        emailService.sendPasswordSetupInvitation(
                savedUser.getEmail(),
                savedUser.getName(),
                rawToken);

        return toUserResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {

        String currentEmail = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findAllByEmailNot(currentEmail, pageable)
                .map(this::toUserResponse);
    }

    @Transactional
    public UserResponse updateUserStatus(Long id, boolean enabled) {
        User user = getUserById(id);

       
        if (!enabled) {
            tokenRepository.deleteByUser_Id(user.getId());
        }

        user.setEnabled(enabled);
        return toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUserRole(
            Long id, String requestedRoleName) {

        String roleName = requestedRoleName
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!roleName.equals("ADMIN") && !roleName.equals("USER")) {
            throw new IllegalArgumentException(
                    "Role must be ADMIN or USER");
        }

        User user = getUserById(id);

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException(
                        "Role not found in database: " + roleName));

        user.getRoles().clear();
        user.getRoles().add(role);

        return toUserResponse(userRepository.save(user));
    }

    private User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with id: " + id));
    }

    private UserResponse toUserResponse(User user) {
        Set<String> roleNames = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.isEnabled(),
                roleNames);
    }
}
