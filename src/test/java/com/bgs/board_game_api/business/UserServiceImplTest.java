package com.bgs.board_game_api.business;

import com.bgs.board_game_api.business.user.UserServiceImpl;
import com.bgs.board_game_api.domain.userDTO.*;
import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import com.bgs.board_game_api.common.exception.UserAlreadyExistsException;
import com.bgs.board_game_api.common.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.common.security.JwtTokenProvider;
import com.bgs.board_game_api.business.util.LoginRateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private LoginRateLimiter loginRateLimiter;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        testUser = UserEntity.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .lastLogin(LocalDateTime.now())
                .build();
    }

    @Test
    void registerUser_ShouldCreateUser() {
        // Given
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("Password123!")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hashedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        RegisterResponse response = userService.registerUser(request);

        // Then
        assertEquals("User successfully registered", response.getMessage());
        assertNotNull(response.getUser());
        assertEquals(1L, response.getUser().getId());
        assertEquals("testuser", response.getUser().getUsername());
        assertEquals("test@example.com", response.getUser().getEmail());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void registerUser_WithExistingUsername_ShouldThrowException() {
        // Given
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("Password123!")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // When & Then
        assertThrows(UserAlreadyExistsException.class, () -> userService.registerUser(request));
    }

    @Test
    void getUser_ShouldReturnUser() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        UserData userData = userService.getUser(1L);

        // Then
        assertEquals(1L, userData.getId());
        assertEquals("testuser", userData.getUsername());
    }

    @Test
    void getUser_WithInvalidId_ShouldThrowException() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UserNotFoundException.class, () -> userService.getUser(999L));
    }

    @Test
    void loginUser_ShouldReturnTokens() {
        // Given
        LogInRequest request = LogInRequest.builder()
                .email("test@example.com")
                .password("Password123!")
                .build();

        doNothing().when(loginRateLimiter).checkAccountLockout("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("Password123!", "hashedPassword")).thenReturn(true);
        doNothing().when(loginRateLimiter).resetLoginAttempts("test@example.com");
        when(jwtTokenProvider.generateToken(testUser)).thenReturn("accessToken");
        when(jwtTokenProvider.getTokenExpirationTime()).thenReturn(604800L);

        // When
        LogInResponse response = userService.loginUser(request);

        // Then
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        verify(loginRateLimiter).checkAccountLockout("test@example.com");
        verify(loginRateLimiter).resetLoginAttempts("test@example.com");
    }

    @Test
    void loginUser_WithInvalidCredentials_ShouldThrowException() {
        // Given
        LogInRequest request = LogInRequest.builder()
                .email("test@example.com")
                .password("wrongpassword")
                .build();

        doNothing().when(loginRateLimiter).checkAccountLockout("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword")).thenReturn(false);
        doNothing().when(loginRateLimiter).handleFailedLogin("test@example.com");

        // When & Then
        assertThrows(AuthenticationFailedException.class, () -> userService.loginUser(request));
        verify(loginRateLimiter).handleFailedLogin("test@example.com");
    }

    @Test
    void updateUserPassword_ShouldUpdatePassword() {
        // Given
        UpdateUserPasswordRequest request = UpdateUserPasswordRequest.builder()
                .id(1L)
                .currentPassword("oldPassword")
                .newPassword("NewPassword123!")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPassword", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("newHashedPassword");

        // When
        userService.updateUserPassword(request);

        // Then
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void updateUserPassword_WithWrongCurrentPassword_ShouldThrowException() {
        // Given
        UpdateUserPasswordRequest request = UpdateUserPasswordRequest.builder()
                .id(1L)
                .currentPassword("wrongPassword")
                .newPassword("NewPassword123!")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        // When & Then
        assertThrows(AuthenticationFailedException.class, () -> userService.updateUserPassword(request));
    }
}