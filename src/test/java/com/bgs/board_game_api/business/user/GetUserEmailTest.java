package com.bgs.board_game_api.business.user;

import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUserEmailTest {

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUserEmail_WithUserDetailsPrincipal_ShouldReturnEmail() {
        // Given
        String expectedEmail = "test@example.com";
        UserDetails userDetails = User.builder()
                .username(expectedEmail)
                .password("password")
                .authorities(Collections.emptyList())
                .build();

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);

        // When
        String result = GetUserEmail.getCurrentUserEmail();

        // Then
        assertEquals(expectedEmail, result);
    }

    @Test
    void getCurrentUserEmail_WithStringPrincipal_ShouldReturnString() {
        // Given
        String expectedEmail = "test@example.com";

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(expectedEmail);

        // When
        String result = GetUserEmail.getCurrentUserEmail();

        // Then
        assertEquals(expectedEmail, result);
    }

    @Test
    void getCurrentUserEmail_WithNullAuthentication_ShouldThrowException() {
        // Given
        when(securityContext.getAuthentication()).thenReturn(null);

        // When & Then
        AuthenticationFailedException exception = assertThrows(
                AuthenticationFailedException.class,
                GetUserEmail::getCurrentUserEmail
        );
        assertEquals("No authenticated user found", exception.getMessage());
    }

    @Test
    void getCurrentUserEmail_WithUnauthenticatedUser_ShouldThrowException() {
        // Given
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);

        // When & Then
        AuthenticationFailedException exception = assertThrows(
                AuthenticationFailedException.class,
                GetUserEmail::getCurrentUserEmail
        );
        assertEquals("No authenticated user found", exception.getMessage());
    }

    @Test
    void getCurrentUserEmail_WithNonUserDetailsPrincipal_ShouldReturnToString() {
        // Given
        Object customPrincipal = new Object() {
            @Override
            public String toString() {
                return "custom@example.com";
            }
        };

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(customPrincipal);

        // When
        String result = GetUserEmail.getCurrentUserEmail();

        // Then
        assertEquals("custom@example.com", result);
    }
}

