package com.bgs.board_game_api.business.user;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bgs.board_game_api.common.exception.AuthenticationFailedException;
import com.bgs.board_game_api.common.exception.UserAlreadyExistsException;
import com.bgs.board_game_api.common.exception.UserNotFoundException;
import com.bgs.board_game_api.common.security.JwtTokenProvider;
import com.bgs.board_game_api.dto.user.*;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;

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
        UserDto userDto = userService.getUser(1L);

        // Then
        assertEquals(1L, userDto.getId());
        assertEquals("testuser", userDto.getUsername());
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

    @Test
    void registerUser_WithExistingEmail_ShouldThrowException() {
        // Given
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .email("test@example.com")
                .password("Password123!")
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // When & Then
        assertThrows(UserAlreadyExistsException.class, () -> userService.registerUser(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void getUsers_ShouldReturnAllUsers() {
        // Given
        UserEntity user1 = UserEntity.builder()
                .id(1L)
                .username("user1")
                .email("user1@example.com")
                .password("hash1")
                .build();
        UserEntity user2 = UserEntity.builder()
                .id(2L)
                .username("user2")
                .email("user2@example.com")
                .password("hash2")
                .build();

        when(userRepository.findAll()).thenReturn(Arrays.asList(user1, user2));

        BaseUserRequest request = BaseUserRequest.builder().build();

        // When
        GetAllUsersResponse response = userService.getUsers(request);

        // Then
        assertNotNull(response);
        assertEquals(2, response.getTotalCount());
        assertEquals(2, response.getUsers().size());
        assertEquals(1L, response.getUsers().get(0).getId());
        assertEquals(2L, response.getUsers().get(1).getId());
    }

    @Test
    void deleteUser_ShouldDeleteUser() {
        // Given
        long userId = 1L;
        doNothing().when(userRepository).deleteById(userId);

        // When
        userService.deleteUser(userId);

        // Then
        verify(userRepository).deleteById(userId);
    }

    @Test
    void updateUsername_ShouldUpdateUsername() {
        // Given
        UpdateUsernameRequest request = UpdateUsernameRequest.builder()
                .id(1L)
                .username("newusername")
                .build();

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        userService.updateUsername(request);

        // Then
        verify(userRepository).save(argThat(user -> user.getId().equals(1L) &&
                user.getUsername().equals("newusername") &&
                user.getEmail().equals(testUser.getEmail())));
    }

    @Test
    void updateUsername_WithNonExistentUser_ShouldThrowException() {
        // Given
        UpdateUsernameRequest request = UpdateUsernameRequest.builder()
                .id(999L)
                .username("newusername")
                .build();

        when(userRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThrows(UserNotFoundException.class, () -> userService.updateUsername(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void updateUserEmail_ShouldUpdateEmail() {
        // Given
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .id(1L)
                .email("newemail@example.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("newemail@example.com")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        userService.updateUserEmail(request);

        // Then
        verify(userRepository).save(argThat(user -> user.getId().equals(1L) &&
                user.getEmail().equals("newemail@example.com")));
    }

    @Test
    void updateUserEmail_WithExistingEmailForOtherUser_ShouldThrowException() {
        // Given
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .id(1L)
                .email("existing@example.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // When & Then
        assertThrows(UserAlreadyExistsException.class, () -> userService.updateUserEmail(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void updateUserEmail_WithSameEmail_ShouldNotThrowException() {
        // Given - updating to the same email should be allowed
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .id(1L)
                .email("test@example.com") // Same as testUser's email
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When & Then - should not throw exception
        assertDoesNotThrow(() -> userService.updateUserEmail(request));
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void updateUserEmail_WithNonExistentUser_ShouldThrowException() {
        // Given
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .id(999L)
                .email("newemail@example.com")
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UserNotFoundException.class, () -> userService.updateUserEmail(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void loginUser_WithLockedAccount_ShouldThrowException() {
        // Given
        LogInRequest request = LogInRequest.builder()
                .email("test@example.com")
                .password("Password123!")
                .build();

        doThrow(new AuthenticationFailedException("Account is temporarily locked"))
                .when(loginRateLimiter).checkAccountLockout("test@example.com");

        // When & Then
        assertThrows(AuthenticationFailedException.class, () -> userService.loginUser(request));
        verify(userRepository, never()).findByEmail(anyString());
        verify(loginRateLimiter, never()).resetLoginAttempts(anyString());
    }

    @Test
    void loginUser_WithUserNotFound_ShouldThrowException() {
        // Given
        LogInRequest request = LogInRequest.builder()
                .email("nonexistent@example.com")
                .password("Password123!")
                .build();

        doNothing().when(loginRateLimiter).checkAccountLockout("nonexistent@example.com");
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());
        doNothing().when(loginRateLimiter).handleFailedLogin("nonexistent@example.com");

        // When & Then
        assertThrows(AuthenticationFailedException.class, () -> userService.loginUser(request));
        verify(loginRateLimiter).handleFailedLogin("nonexistent@example.com");
    }

    @Test
    void loadUserByUsername_ShouldReturnUserDetails() {
        // Given
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // When
        UserDetails userDetails = userService.loadUserByUsername("test@example.com");

        // Then
        assertNotNull(userDetails);
        assertEquals("test@example.com", userDetails.getUsername());
        assertEquals("hashedPassword", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void loadUserByUsername_WithNonExistentUser_ShouldThrowException() {
        // Given
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // When & Then
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userService.loadUserByUsername("nonexistent@example.com"));
        assertTrue(exception.getMessage().contains("User not found with email"));
    }

    @Test
    void loginUser_ShouldUpdateLastLoginTime() {
        // Given
        LogInRequest request = LogInRequest.builder()
                .email("test@example.com")
                .password("Password123!")
                .build();

        UserEntity userWithoutLastLogin = UserEntity.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .lastLogin(null)
                .build();

        doNothing().when(loginRateLimiter).checkAccountLockout("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(userWithoutLastLogin));
        when(passwordEncoder.matches("Password123!", "hashedPassword")).thenReturn(true);
        doNothing().when(loginRateLimiter).resetLoginAttempts("test@example.com");
        when(jwtTokenProvider.generateToken(any(UserEntity.class))).thenReturn("accessToken");
        when(jwtTokenProvider.getTokenExpirationTime()).thenReturn(604800L);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userWithoutLastLogin);

        // When
        userService.loginUser(request);

        // Then
        verify(userRepository).save(argThat(user -> user.getLastLogin() != null));
    }
}
