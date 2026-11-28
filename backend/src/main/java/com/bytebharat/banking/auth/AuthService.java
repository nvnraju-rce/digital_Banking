package com.bytebharat.banking.auth;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int MAX_RESET_ATTEMPTS = 5;
    private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(15);
    private static final Duration RESET_CODE_TTL = Duration.ofMinutes(10);
    private static final Duration RESET_REQUEST_COOLDOWN = Duration.ofMinutes(1);
    private static final String GENERIC_RESET_MESSAGE =
            "If the account details match, a reset code has been sent to the registered email address.";
    private static final String INVALID_CREDENTIALS = "Invalid user ID or password.";

    private final DigitalUserRepository users;
    private final PasswordResetChallengeRepository resetChallenges;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final PasswordResetEmailService resetEmail;
    private final boolean demoDataEnabled;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(DigitalUserRepository users, PasswordResetChallengeRepository resetChallenges,
            PasswordEncoder encoder, JwtService jwt, PasswordResetEmailService resetEmail,
            @Value("${app.demo-data.enabled:false}") boolean demoDataEnabled) {
        this.users = users;
        this.resetChallenges = resetChallenges;
        this.encoder = encoder;
        this.jwt = jwt;
        this.resetEmail = resetEmail;
        this.demoDataEnabled = demoDataEnabled;
    }

    @Transactional(noRollbackFor = AuthFailure.class)
    public AuthModels.LoginResponse login(String userId, String password) {
        if (userId == null || userId.isBlank() || password == null || password.isEmpty()) {
            throw new AuthFailure(INVALID_CREDENTIALS);
        }
        DigitalUser user = users.findForLogin(userId.trim()).orElse(null);
        if (user == null) {
            // Keep the response and approximate password-hash cost consistent for unknown users.
            encoder.matches(password, "$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy");
            throw new AuthFailure(INVALID_CREDENTIALS);
        }

        Instant now = Instant.now();
        if (!user.isActiveFlag()) throw new AuthFailure(INVALID_CREDENTIALS);
        if (user.isLockFlag()) {
            if (user.getLockedUntil() != null && now.isBefore(user.getLockedUntil())) {
                throw new AuthFailure(INVALID_CREDENTIALS);
            }
            user.unlockExpired();
        }
        boolean passwordMatches = encoder.matches(password, user.getPasswordHash());
        if (!demoDataEnabled && "customer".equalsIgnoreCase(user.getUserId())
                && "Banking@12345".equals(password)) {
            throw new AuthFailure(INVALID_CREDENTIALS);
        }
        if (!passwordMatches) {
            user.recordFailure(MAX_LOGIN_ATTEMPTS, now.plus(LOGIN_LOCK_DURATION));
            throw new AuthFailure(INVALID_CREDENTIALS);
        }
        user.recordSuccess(now);
        return jwt.issue(user);
    }

    @Transactional
    public String requestPasswordReset(String userId, String emailId) {
        if (userId == null || userId.isBlank() || emailId == null || emailId.isBlank()) {
            return GENERIC_RESET_MESSAGE;
        }
        DigitalUser candidate = users.findByUserIdIgnoreCase(userId.trim()).orElse(null);
        if (candidate == null) return GENERIC_RESET_MESSAGE;

        // Serialize reset requests for this account so simultaneous requests cannot race.
        DigitalUser user = users.findForLogin(candidate.getUserId()).orElse(null);
        if (user == null || !user.isActiveFlag() || !user.getEmailId().equalsIgnoreCase(emailId.trim())) {
            return GENERIC_RESET_MESSAGE;
        }

        String challengeId = user.getUserId().toLowerCase(Locale.ROOT);
        Instant now = Instant.now();
        PasswordResetChallengeRecord previous = resetChallenges.findById(challengeId).orElse(null);
        if (previous != null && previous.getCreatedAt().isAfter(now.minus(RESET_REQUEST_COOLDOWN))) {
            return GENERIC_RESET_MESSAGE;
        }

        String code = String.format(Locale.ROOT, "%06d", secureRandom.nextInt(1_000_000));
        PasswordResetChallengeRecord challenge = new PasswordResetChallengeRecord(
                challengeId, encoder.encode(code), now, now.plus(RESET_CODE_TTL));
        resetChallenges.save(challenge);
        try {
            resetEmail.sendResetCode(user.getEmailId(), user.getName(), code);
        } catch (PasswordResetEmailService.MailDeliveryFailure failure) {
            resetChallenges.deleteById(challengeId);
            LOGGER.warn("Password reset email delivery failed; the request was not completed.");
        }
        return GENERIC_RESET_MESSAGE;
    }

    @Transactional(noRollbackFor = AuthFailure.class)
    public void completePasswordReset(String userId, String code, String newPassword) {
        if (userId == null || userId.isBlank() || code == null || !code.matches("\\d{6}")
                || newPassword == null || newPassword.getBytes(StandardCharsets.UTF_8).length < 12
                || newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AuthFailure("Enter a valid reset code and a password between 12 and 72 UTF-8 bytes.");
        }

        String challengeId = userId.trim().toLowerCase(Locale.ROOT);
        PasswordResetChallengeRecord challenge = resetChallenges.findForUpdate(challengeId).orElse(null);
        Instant now = Instant.now();
        if (challenge == null) throw new AuthFailure("Reset code is invalid or expired.");
        if (!now.isBefore(challenge.getExpiresAt()) || challenge.getFailedAttempts() >= MAX_RESET_ATTEMPTS) {
            resetChallenges.delete(challenge);
            throw new AuthFailure("Reset code is invalid or expired.");
        }
        if (!encoder.matches(code, challenge.getCodeHash())) {
            challenge.recordFailedAttempt();
            if (challenge.getFailedAttempts() >= MAX_RESET_ATTEMPTS) resetChallenges.delete(challenge);
            throw new AuthFailure("Reset code is invalid or expired.");
        }

        DigitalUser user = users.findByUserIdIgnoreCase(userId.trim()).orElse(null);
        resetChallenges.delete(challenge);
        if (user == null || !user.isActiveFlag()) throw new AuthFailure("Reset code is invalid or expired.");
        user.changePassword(encoder.encode(newPassword));
    }

    @Transactional
    public AuthModels.UserDetails updateProfile(String userId, String name, String mobileNo, String emailId) {
        DigitalUser user = users.findByUserIdIgnoreCase(userId)
                .orElseThrow(() -> new AuthFailure("User was not found."));
        if (name == null || name.isBlank() || name.trim().length() > 120
                || mobileNo == null || mobileNo.isBlank() || mobileNo.trim().length() > 25
                || emailId == null || emailId.isBlank() || emailId.trim().length() > 180
                || !emailId.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new AuthFailure("Enter a valid name, mobile number, and email address.");
        }
        user.updateProfile(name.trim(), mobileNo.trim(), emailId.trim());
        return users.save(user).toUserDetails();
    }

    @Transactional(readOnly = true)
    public AuthModels.UserDetails currentUser(String userId) {
        return users.findByUserIdIgnoreCase(userId).map(DigitalUser::toUserDetails)
                .orElseThrow(() -> new AuthFailure("User was not found."));
    }

    public static class AuthFailure extends RuntimeException {
        public AuthFailure(String message) { super(message); }
    }
}
