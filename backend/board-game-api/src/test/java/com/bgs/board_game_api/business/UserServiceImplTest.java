package com.bgs.board_game_api.business;

import com.bgs.board_game_api.business.user.UserServiceImpl;
import com.bgs.board_game_api.domain.userDTO.*;
import com.bgs.board_game_api.exception.UserAlreadyExistsException;
import com.bgs.board_game_api.exception.UserNotFoundException;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.bgs.board_game_api.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
//    @Mock
//    private AuthenticationManager authenticationManager;
//    @Mock
//    private JwtTokenProvider jwtTokenProvider;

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
                .password("password123")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

        // When
        RegisterResponse response = userService.registerUser(request);

        // Then
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUsername());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void registerUser_WithExistingUsername_ShouldThrowException() {
        // Given
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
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
}