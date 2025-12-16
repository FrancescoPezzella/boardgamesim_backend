package com.bgs.board_game_api.integration;

import com.bgs.board_game_api.dto.user.RegisterRequest;
import com.bgs.board_game_api.dto.user.RegisterResponse;
import com.bgs.board_game_api.persistence.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "jwt.secret.key=test-secret-key-for-integration-tests-must-be-at-least-64-characters-long-for-hmac-sha512-algorithm",
        "jwt.token-expiration=604800"
})
class AuthControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    public RegisterRequest request;
    public ResponseEntity<RegisterResponse> response;
    public HttpEntity<RegisterRequest> requestEntity;

    @BeforeEach
    void setUp() {
        request = RegisterRequest.builder()
                .username("TestUser")
                .email("Test@example.com")
                .password("Password123")
                .build();

        requestEntity = new HttpEntity<>(request);

        response = restTemplate.postForEntity(
                "http://localhost:" + port + "/auth/register",
                requestEntity,
                RegisterResponse.class
        );
    }

    @AfterEach
    void tearDown() {
        userRepository.findByEmail("Test@example.com").ifPresent(userRepository::delete);
    }

    @Test
    void registerUser_WithValidData_ShouldCreateUser() {
        // Arrange & Act
        // In setup

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getUser());
        assertEquals("TestUser", response.getBody().getUser().getUsername());
        assertEquals("Test@example.com", response.getBody().getUser().getEmail());
        assertNotNull(response.getBody().getUser().getId());
        assertTrue(userRepository.existsByUsername("TestUser"));
        assertTrue(userRepository.existsByEmail("Test@example.com"));
    }

    @Test
    void registerUser_WithDuplicateUsername_ShouldReturnConflict() {
        // Arrange & Act: A user already exists
        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .username("TestUser")
                .email("Test@example.com")
                .password("Password123")
                .build();

        HttpEntity<RegisterRequest> duplicateEntity = new HttpEntity<>(duplicateRequest);
        ResponseEntity<String> responseLocal = restTemplate.postForEntity(
                "http://localhost:" + port + "/auth/register",
                duplicateEntity,
                String.class
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT, responseLocal.getStatusCode());
        assertNotNull(responseLocal.getBody());
        assertTrue(responseLocal.getBody().contains("Username already taken"));
    }

    @Test
    void registerUser_WithDuplicateEmail_ShouldReturnConflict() {
        // Arrange & Act: A user already exists
        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .username("TestUser2")
                .email("Test@example.com")
                .password("Password123")
                .build();

        HttpEntity<RegisterRequest> duplicateEntity = new HttpEntity<>(duplicateRequest);
        ResponseEntity<String> responseLocal = restTemplate.postForEntity(
                "http://localhost:" + port + "/auth/register",
                duplicateEntity,
                String.class
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT, responseLocal.getStatusCode());
        assertNotNull(responseLocal.getBody());
        assertTrue(responseLocal.getBody().contains("Email already registered"));
    }

}
