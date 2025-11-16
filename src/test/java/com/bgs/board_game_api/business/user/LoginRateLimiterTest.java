package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LoginRateLimiterTest {

    @InjectMocks
    private LoginRateLimiter loginRateLimiter;

    private static final String TEST_EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        // Clear any existing state by resetting attempts
        loginRateLimiter.resetLoginAttempts(TEST_EMAIL);
    }

    @Test
    void checkAccountLockout_WhenNotLocked_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> loginRateLimiter.checkAccountLockout(TEST_EMAIL));
    }

    @Test
    void checkAccountLockout_WhenLocked_ShouldThrowException() {
        // Given - lock the account by making max failed attempts
        for (int i = 0; i < 5; i++) {
            loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        }

        // When & Then
        AuthenticationFailedException exception = assertThrows(
                AuthenticationFailedException.class,
                () -> loginRateLimiter.checkAccountLockout(TEST_EMAIL)
        );
        assertTrue(exception.getMessage().contains("Account is temporarily locked"));
    }

    @Test
    void handleFailedLogin_ShouldIncrementAttempts() {
        // When
        loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        loginRateLimiter.handleFailedLogin(TEST_EMAIL);

        // Then - should not be locked yet (only 2 attempts)
        assertDoesNotThrow(() -> loginRateLimiter.checkAccountLockout(TEST_EMAIL));
    }

    @Test
    void handleFailedLogin_AfterMaxAttempts_ShouldLockAccount() {
        // Given - make exactly MAX_LOGIN_ATTEMPTS (5) failed attempts
        for (int i = 0; i < 5; i++) {
            loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        }

        // When & Then - account should be locked
        assertThrows(
                AuthenticationFailedException.class,
                () -> loginRateLimiter.checkAccountLockout(TEST_EMAIL)
        );
    }

    @Test
    void handleFailedLogin_MoreThanMaxAttempts_ShouldStillLockAccount() {
        // Given - make more than MAX_LOGIN_ATTEMPTS failed attempts
        for (int i = 0; i < 7; i++) {
            loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        }

        // When & Then - account should be locked
        assertThrows(
                AuthenticationFailedException.class,
                () -> loginRateLimiter.checkAccountLockout(TEST_EMAIL)
        );
    }

    @Test
    void resetLoginAttempts_ShouldClearLockout() {
        // Given - lock the account
        for (int i = 0; i < 5; i++) {
            loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        }
        assertThrows(AuthenticationFailedException.class, 
                () -> loginRateLimiter.checkAccountLockout(TEST_EMAIL));

        // When - reset attempts
        loginRateLimiter.resetLoginAttempts(TEST_EMAIL);

        // Then - account should no longer be locked
        assertDoesNotThrow(() -> loginRateLimiter.checkAccountLockout(TEST_EMAIL));
    }

    @Test
    void resetLoginAttempts_ShouldAllowNewLoginAttempts() {
        // Given - make some failed attempts
        loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        loginRateLimiter.handleFailedLogin(TEST_EMAIL);

        // When - reset
        loginRateLimiter.resetLoginAttempts(TEST_EMAIL);

        // Then - should be able to make new attempts without immediate lockout
        loginRateLimiter.handleFailedLogin(TEST_EMAIL);
        assertDoesNotThrow(() -> loginRateLimiter.checkAccountLockout(TEST_EMAIL));
    }

    @Test
    void multipleUsers_ShouldHaveIndependentRateLimiting() {
        // Given
        String email1 = "user1@example.com";
        String email2 = "user2@example.com";

        // When - lock account for user1
        for (int i = 0; i < 5; i++) {
            loginRateLimiter.handleFailedLogin(email1);
        }

        // Then - user1 should be locked, user2 should not be
        assertThrows(AuthenticationFailedException.class, 
                () -> loginRateLimiter.checkAccountLockout(email1));
        assertDoesNotThrow(() -> loginRateLimiter.checkAccountLockout(email2));
    }
}

