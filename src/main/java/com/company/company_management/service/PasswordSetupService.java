
package com.company.company_management.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.company_management.entity.PasswordSetupToken;
import com.company.company_management.entity.User;
import com.company.company_management.repository.PasswordSetupTokenRepository;

@Service
public class PasswordSetupService {

    private final PasswordSetupTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordSetupService(
            PasswordSetupTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder) {
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String createInvitation(User user) {

        // Invalidate previous invitations for this user.
        tokenRepository.deleteByUser_Id(user.getId());

        // Generate a cryptographically secure random token.
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the token hash.
        String tokenHash = hashToken(rawToken);

        PasswordSetupToken invitation = new PasswordSetupToken();
        invitation.setUser(user);
        invitation.setTokenHash(tokenHash);
        invitation.setExpiresAt(
                LocalDateTime.now().plusMinutes(30));

        tokenRepository.save(invitation);

        return rawToken;
    }

    @Transactional(readOnly = true)
    public void validateInvitation(String rawToken) {
        findValidInvitation(rawToken);
    }

    @Transactional
    public void setPassword(
            String rawToken,
            String newPassword) {

        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required");
        }

        if (newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }

        PasswordSetupToken invitation =
                findValidInvitation(rawToken);

        User user = invitation.getUser();

        // Store the encoded password, never the raw password.
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setEnabled(true);
        // Mark the invitation as consumed.
        invitation.setUsedAt(LocalDateTime.now());
    }

    private PasswordSetupToken findValidInvitation(
            String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid or expired invitation");
        }

        String tokenHash = hashToken(rawToken);

        PasswordSetupToken invitation =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired invitation"));

        if (invitation.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Invalid or expired invitation");
        }

        if (invitation.getExpiresAt() == null
                || !invitation.getExpiresAt()
                        .isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid or expired invitation");
        }

        return invitation;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not generate invitation token",
                    exception);
        }
    }
}
