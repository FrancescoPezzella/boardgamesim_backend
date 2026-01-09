package com.bgs.board_game_api.api.simple;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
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
class GameControllerE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getGame_NonExistentGame_Returns404() {
        // Arrange: Non-existent game ID

        // Act: Try to GET game with ID 9999 (should not exist)
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/games/9999",
                String.class
        );

        // Assert: Should return 404 Not Found
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

}
