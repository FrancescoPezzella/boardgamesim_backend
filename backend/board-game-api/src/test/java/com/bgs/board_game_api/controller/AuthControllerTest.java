package com.bgs.board_game_api.controller;

import com.bgs.board_game_api.business.LoginUseCase;
import com.bgs.board_game_api.business.LogoutUseCase;
import com.bgs.board_game_api.business.RegisterUseCase;
import com.bgs.board_game_api.domain.user.LogInRequest;
import com.bgs.board_game_api.domain.user.LogInResponse;
import com.bgs.board_game_api.domain.user.LogOutRequest;
import com.bgs.board_game_api.domain.user.RegisterRequest;
import com.bgs.board_game_api.domain.user.RegisterResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

        @Mock
        private RegisterUseCase registerUseCase;

        @Mock
        private LoginUseCase loginUseCase;

        @Mock
        private LogoutUseCase logoutUseCase;

        @InjectMocks
        private AuthController authController;

        private MockMvc mockMvc;
        private ObjectMapper objectMapper;

        @BeforeEach
        void setUp() {
                mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
                objectMapper = new ObjectMapper();
        }

        @Test
        void register_WithValidRequest_ShouldReturnCreated() throws Exception {
                // Arrange
                RegisterRequest request = RegisterRequest.builder()
                                .username("testuser")
                                .email("test@example.com")
                                .password("password123")
                                .build();

                RegisterResponse response = RegisterResponse.builder()
                                .userId(1L)
                                .username("testuser")
                                .email("test@example.com")
                                .message("User registered successfully")
                                .build();

                when(registerUseCase.registerUser(any(RegisterRequest.class))).thenReturn(response);

                // Act & Assert
                mockMvc.perform(post("/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.userId").value(1))
                                .andExpect(jsonPath("$.username").value("testuser"))
                                .andExpect(jsonPath("$.email").value("test@example.com"))
                                .andExpect(jsonPath("$.message").value("User registered successfully"));
        }

        @Test
        void register_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
                // Arrange
                RegisterRequest request = RegisterRequest.builder()
                                .username("") // Invalid: empty username
                                .email("invalid-email") // Invalid: malformed email
                                .password("") // Invalid: empty password
                                .build();

                // Act & Assert
                mockMvc.perform(post("/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void login_WithValidCredentials_ShouldReturnOk() throws Exception {
                // Arrange
                LogInRequest request = LogInRequest.builder()
                                .email("test@example.com")
                                .password("password123")
                                .build();

                LogInResponse.UserInfo userInfo = LogInResponse.UserInfo.builder()
                                .id(1L)
                                .username("testuser")
                                .email("test@example.com")
                                .build();

                LogInResponse response = LogInResponse.builder()
                                .accessToken("access-token-123")
                                .refreshToken("refresh-token-123")
                                .tokenType("Bearer")
                                .expiresIn(3600L)
                                .user(userInfo)
                                .build();

                when(loginUseCase.loginUser(any(LogInRequest.class))).thenReturn(response);

                // Act & Assert
                mockMvc.perform(post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.accessToken").value("access-token-123"))
                                .andExpect(jsonPath("$.refreshToken").value("refresh-token-123"))
                                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                                .andExpect(jsonPath("$.expiresIn").value(3600))
                                .andExpect(jsonPath("$.user.id").value(1))
                                .andExpect(jsonPath("$.user.username").value("testuser"))
                                .andExpect(jsonPath("$.user.email").value("test@example.com"));
        }

        @Test
        void login_WithInvalidCredentials_ShouldReturnBadRequest() throws Exception {
                // Arrange
                LogInRequest request = LogInRequest.builder()
                                .email("") // Invalid: empty email
                                .password("") // Invalid: empty password
                                .build();

                // Act & Assert
                mockMvc.perform(post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void logout_WithValidToken_ShouldReturnNoContent() throws Exception {
                // Arrange
                LogOutRequest request = LogOutRequest.builder()
                                .accessToken("valid-access-token")
                                .build();

                // Mock the void method - no return value needed
                doNothing().when(logoutUseCase).logoutUser(any(LogOutRequest.class));

                // Act & Assert
                mockMvc.perform(post("/auth/logout")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isNoContent());
        }

        @Test
        void logout_WithInvalidToken_ShouldThrowException() throws Exception {
                // Arrange
                LogOutRequest request = LogOutRequest.builder()
                                .accessToken("invalid-access-token")
                                .build();

                // Mock the void method to throw an exception for invalid token
                doThrow(new IllegalArgumentException("Invalid token"))
                                .when(logoutUseCase).logoutUser(any(LogOutRequest.class));

                // Act & Assert
                mockMvc.perform(post("/auth/logout")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void logout_WithEmptyToken_ShouldReturnBadRequest() throws Exception {
                // Arrange
                LogOutRequest request = LogOutRequest.builder()
                                .accessToken("") // Invalid: empty token
                                .build();

                // Act & Assert
                mockMvc.perform(post("/auth/logout")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void register_WithNullRequestBody_ShouldReturnBadRequest() throws Exception {
                // Act & Assert
                mockMvc.perform(post("/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(""))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void login_WithNullRequestBody_ShouldReturnBadRequest() throws Exception {
                // Act & Assert
                mockMvc.perform(post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(""))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void logout_WithNullRequestBody_ShouldReturnBadRequest() throws Exception {
                // Act & Assert
                mockMvc.perform(post("/auth/logout")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(""))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void register_WithMissingContentType_ShouldReturnUnsupportedMediaType() throws Exception {
                // Arrange
                RegisterRequest request = RegisterRequest.builder()
                                .username("testuser")
                                .email("test@example.com")
                                .password("password123")
                                .build();

                // Act & Assert
                mockMvc.perform(post("/auth/register")
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnsupportedMediaType());
        }

        @Test
        void login_WithMissingContentType_ShouldReturnUnsupportedMediaType() throws Exception {
                // Arrange
                LogInRequest request = LogInRequest.builder()
                                .email("test@example.com")
                                .password("password123")
                                .build();

                // Act & Assert
                mockMvc.perform(post("/auth/login")
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnsupportedMediaType());
        }

        @Test
        void logout_WithMissingContentType_ShouldReturnUnsupportedMediaType() throws Exception {
                // Arrange
                LogOutRequest request = LogOutRequest.builder()
                                .accessToken("valid-token")
                                .build();

                // Act & Assert
                mockMvc.perform(post("/auth/logout")
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnsupportedMediaType());
        }
}
