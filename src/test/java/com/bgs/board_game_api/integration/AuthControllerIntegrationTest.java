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
        "spring.flyway.enabled=false"
})
public class AuthControllerIntegrationTest {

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
                .username("testuser")
                .email("test@example.com")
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
        userRepository.findByEmail("test@example.com").ifPresent(userRepository::delete);
    }

    @Test
    void registerUser_WithValidData_ShouldCreateUser() {
        // Given & When

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getUser());
        assertEquals("testuser", response.getBody().getUser().getUsername());
        assertEquals("test@example.com", response.getBody().getUser().getEmail());
        assertNotNull(response.getBody().getUser().getId());
        assertTrue(userRepository.existsByUsername("testuser"));
        assertTrue(userRepository.existsByEmail("test@example.com"));
    }

    @Test
    void registerUser_WithDuplicateUsername_ShouldReturnConflict() {
        // Given & When: A user already exists
        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("Password123")
                .build();

        HttpEntity<RegisterRequest> duplicateEntity = new HttpEntity<>(duplicateRequest);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/auth/register",
                duplicateEntity,
                String.class
        );

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Username already taken"));
    }

    @Test
    void registerUser_WithDuplicateEmail_ShouldReturnConflict() {
        // Given & When: A user already exists
        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .username("testuser2")
                .email("test@example.com")
                .password("Password123")
                .build();

        HttpEntity<RegisterRequest> duplicateEntity = new HttpEntity<>(duplicateRequest);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/auth/register",
                duplicateEntity,
                String.class
        );

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Email already registered"));
    }

}
