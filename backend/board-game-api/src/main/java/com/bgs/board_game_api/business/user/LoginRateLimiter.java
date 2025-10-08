package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;


// Handles login rate limiting to prevent brute-force attacks.
// Also provides utility for getting the current authenticated user.
@Component
@Slf4j
public class LoginRateLimiter {

    private final ConcurrentHashMap<String, AtomicInteger> loginAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LocalDateTime> lockedAccounts = new ConcurrentHashMap<>();

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 1;

    // Checks if an account is currently locked due to failed login attempts.
    public void checkAccountLockout(String email) {
        LocalDateTime lockoutTime = lockedAccounts.get(email);
        if (lockoutTime != null) {
            if (LocalDateTime.now().isBefore(lockoutTime.plusMinutes(LOCKOUT_DURATION_MINUTES))) {
                throw new AuthenticationFailedException(
                        "Account is temporarily locked due to multiple failed login attempts. Please try again later.");
            } else {
                // Lockout period has expired, remove from locked accounts
                lockedAccounts.remove(email);
                loginAttempts.remove(email);
                log.info("Account lockout expired for email: {}", email);
            }
        }
    }

    // Handles failed login attempt and implements rate limiting.
    public void handleFailedLogin(String email) {
        AtomicInteger attempts = loginAttempts.computeIfAbsent(email, k -> new AtomicInteger(0));
        int currentAttempts = attempts.incrementAndGet();

        if (currentAttempts >= MAX_LOGIN_ATTEMPTS) {
            lockedAccounts.put(email, LocalDateTime.now());
            log.warn("Account locked for email: {} due to {} failed login attempts", email, currentAttempts);
        } else {
            log.warn("Failed login attempt {} for email: {}", currentAttempts, email);
        }
    }

    // Resets login attempts and removes account lockout after successful login.
    public void resetLoginAttempts(String email) {
        loginAttempts.remove(email);
        lockedAccounts.remove(email);
        log.debug("Login attempts reset for email: {}", email);
    }

    // Gets the email of the currently authenticated user from SecurityContext.
    public static String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationFailedException("No authenticated user found");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}
