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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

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
        // Arrange
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("Password123!")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hashedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // Act
        RegisterResponse response = userService.registerUser(request);

        // Assert
        assertEquals("User successfully registered", response.getMessage());
        assertNotNull(response.getUser());
        assertEquals(1L, response.getUser().getId());
        assertEquals("testuser", response.getUser().getUsername());
        assertEquals("test@example.com", response.getUser().getEmail());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void registerUser_WithExistingUsername_ShouldThrowException() {
        // Arrange
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("Password123!")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.registerUser(request));
    }

    @Test
    void getUser_ShouldReturnUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        UserDto userDto = userService.getUser(1L);

        // Assert
        assertEquals(1L, userDto.getId());
        assertEquals("testuser", userDto.getUsername());
    }

    @Test
    void getUser_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> userService.getUser(999L));
    }

    @Test
    void loginUser_ShouldReturnTokens() {
        // Arrange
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

        // Act
        LogInResponse response = userService.loginUser(request);

        // Assert
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        verify(loginRateLimiter).checkAccountLockout("test@example.com");
        verify(loginRateLimiter).resetLoginAttempts("test@example.com");
    }

    @Test
    void loginUser_WithInvalidCredentials_ShouldThrowException() {
        // Arrange
        LogInRequest request = LogInRequest.builder()
                .email("test@example.com")
                .password("wrongpassword")
                .build();

        doNothing().when(loginRateLimiter).checkAccountLockout("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword")).thenReturn(false);
        doNothing().when(loginRateLimiter).handleFailedLogin("test@example.com");

        // Act & Assert
        assertThrows(AuthenticationFailedException.class, () -> userService.loginUser(request));
        verify(loginRateLimiter).handleFailedLogin("test@example.com");
    }

    @Test
    void updateUserPassword_ShouldUpdatePassword() {
        // Arrange
        UpdateUserPasswordRequest request = UpdateUserPasswordRequest.builder()
                .currentPassword("oldPassword")
                .newPassword("NewPassword123!")
                .build();

        // Mock authenticated user email in SecurityContext
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPassword", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("newHashedPassword");

        // Act
        userService.updateUserPassword(request);

        // Assert
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void updateUserPassword_WithWrongCurrentPassword_ShouldThrowException() {
        // Arrange
        UpdateUserPasswordRequest request = UpdateUserPasswordRequest.builder()
                .currentPassword("wrongPassword")
                .newPassword("NewPassword123!")
                .build();

        // Mock authenticated user email in SecurityContext
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        // Act & Assert
        assertThrows(AuthenticationFailedException.class, () -> userService.updateUserPassword(request));
    }

    @Test
    void registerUser_WithExistingEmail_ShouldThrowException() {
        // Arrange
        RegisterRequest request = RegisterRequest.builder()
                .username("New User")
                .email("test@example.com")
                .password("Password123!")
                .build();

        when(userRepository.existsByUsername("New User")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.registerUser(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void getUsers_ShouldReturnAllUsers() {
        // Arrange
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

        // Act
        GetAllUsersResponse response = userService.getUsers();

        // Assert
        assertNotNull(response);
        assertEquals(2, response.getTotalCount());
        assertEquals(2, response.getUsers().size());
        assertEquals(1L, response.getUsers().get(0).getId());
        assertEquals(2L, response.getUsers().get(1).getId());
    }

    @Test
    void deleteUser_ShouldDeleteUser() {
        // Arrange
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        doNothing().when(userRepository).deleteById(1L);

        // Act
        userService.deleteCurrentUser();

        // Assert
        verify(userRepository).deleteById(1L);
    }

    @Test
    void updateUsername_ShouldUpdateUsername_WhenUserIsAuthenticated() {
        // Arrange
        UpdateUsernameRequest request = UpdateUsernameRequest.builder()
                .username("New Username")
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // Act
        userService.updateUsername(request);

        // Assert
        verify(userRepository).save(argThat(user -> user.getId().equals(1L) &&
                user.getUsername().equals("New Username") &&
                user.getEmail().equals(testUser.getEmail())));
    }

    @Test
    void updateUsername_WithNonExistentUser_ShouldThrowException() {
        // Arrange
        UpdateUsernameRequest request = UpdateUsernameRequest.builder()
                .username("New Username")
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("nonexistent@example.com");

        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> userService.updateUsername(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void updateUserEmail_ShouldUpdateEmail() {
        // Arrange
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .email("newemail@example.com")
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("newemail@example.com")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // Act
        userService.updateUserEmail(request);

        // Assert
        verify(userRepository).save(argThat(user -> user.getId().equals(1L) &&
                user.getEmail().equals("newemail@example.com")));
    }

    @Test
    void updateUserEmail_WithExistingEmailForOtherUser_ShouldThrowException() {
        // Arrange
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .email("existing@example.com")
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.updateUserEmail(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void updateUserEmail_WithSameEmail_ShouldNotThrowException() {
        // Arrange - updating to the same email should be allowed
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .email("test@example.com") // Same as testUser's email
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // Act & Assert - should not throw exception
        assertDoesNotThrow(() -> userService.updateUserEmail(request));
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void updateUserEmail_WithNonExistentUser_ShouldThrowException() {
        // Arrange
        UpdateUserEmailRequest request = UpdateUserEmailRequest.builder()
                .email("newemail@example.com")
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("nonexistent@example.com");

        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> userService.updateUserEmail(request));
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void loginUser_WithLockedAccount_ShouldThrowException() {
        // Arrange
        LogInRequest request = LogInRequest.builder()
                .email("test@example.com")
                .password("Password123!")
                .build();

        doThrow(new AuthenticationFailedException("Account is temporarily locked"))
                .when(loginRateLimiter).checkAccountLockout("test@example.com");

        // Act & Assert
        assertThrows(AuthenticationFailedException.class, () -> userService.loginUser(request));
        verify(userRepository, never()).findByEmail(anyString());
        verify(loginRateLimiter, never()).resetLoginAttempts(anyString());
    }

    @Test
    void loginUser_ShouldUpdateLastLoginTime() {
        // Arrange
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

        // Act
        userService.loginUser(request);

        // Assert
        verify(userRepository).save(argThat(user -> user.getLastLogin() != null));
    }
}
