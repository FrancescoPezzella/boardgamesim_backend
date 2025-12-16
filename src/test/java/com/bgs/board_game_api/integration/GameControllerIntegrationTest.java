package com.bgs.board_game_api.integration;

import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.common.enums.DiceType;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.dto.game.CreateGameRequest;
import com.bgs.board_game_api.dto.game.CreateGameResponse;
import com.bgs.board_game_api.dto.game.GameTileDto;
import com.bgs.board_game_api.dto.game.GetAllGamesResponse;
import com.bgs.board_game_api.dto.user.LogInRequest;
import com.bgs.board_game_api.dto.user.LogInResponse;
import com.bgs.board_game_api.dto.user.RegisterRequest;
import com.bgs.board_game_api.dto.user.RegisterResponse;
import com.bgs.board_game_api.persistence.DeckRepository;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.UserRepository;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.List;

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
class GameControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @LocalServerPort
    private int port;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameTileRepository gameTileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeckRepository deckRepository;

    private String authToken;

    @BeforeEach
    void setUp() {
        // Step 1: Register and login a user to get JWT token
        RegisterRequest registerRequest = RegisterRequest.builder()
                        .username("TestUser")
                        .email("Test@example.com")
                        .password("Password123")
                        .build();

        HttpEntity<RegisterRequest> registerEntity = new HttpEntity<>(registerRequest);
        restTemplate.postForEntity(
                        "http://localhost:" + port + "/auth/register",
                        registerEntity,
                        RegisterResponse.class);

        // Step 2: Login to get JWT token
        LogInRequest loginRequest = LogInRequest.builder()
                        .email("Test@example.com")
                        .password("Password123")
                        .build();

        HttpEntity<LogInRequest> loginEntity = new HttpEntity<>(loginRequest);
        ResponseEntity<LogInResponse> loginResponse = restTemplate.postForEntity(
                        "http://localhost:" + port + "/auth/login",
                        loginEntity,
                        LogInResponse.class);

        // Step 3: Create a deck in the database
        DeckEntity deck = DeckEntity.builder()
                        .deckType(DeckType.GAME_OF_LIFE_DECK)
                        .displayName("Game of Life Deck")
                        .creator(null) // System deck
                        .build();
        deckRepository.save(deck);

        // Extract JWT token
        authToken = loginResponse.getBody().getAccessToken();
    }

    @AfterEach
    void tearDown() {
        gameTileRepository.deleteAll();
        gameRepository.deleteAll();
        deckRepository.findByDeckType(DeckType.GAME_OF_LIFE_DECK).ifPresent(deckRepository::delete);
        userRepository.findByEmail("Test@example.com").ifPresent(userRepository::delete);
    }

    @Test
    void getAllGames_WithNoGames_ShouldReturnEmptyList() {
        // Arrange: No games in database

        // Act: Making GET request to /games
        ResponseEntity<GetAllGamesResponse> response = restTemplate.getForEntity(
                        "http://localhost:" + port + "/games",
                        GetAllGamesResponse.class);

        // Assert: Should return empty list
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getGames());
        assertEquals(0, response.getBody().getTotalCount());
        assertTrue(response.getBody().getGames().isEmpty());
    }

    @Test
    void getAllGames_WithGames_ShouldReturnAllGames() {
        // Arrange: Create a game first
        List<GameTileDto> tiles = Arrays.asList(
                        GameTileDto.builder().position(0).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(1).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(4).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build());

        CreateGameRequest request = CreateGameRequest.builder()
                        .gameName("TestGame1")
                        .gameDescription("TestDescription1")
                        .diceType(DiceType.D6)
                        .deckType(DeckType.GAME_OF_LIFE_DECK)
                        .winConditionType(WinConditionType.REACH_END)
                        .tiles(tiles)
                        .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateGameRequest> requestEntity = new HttpEntity<>(request, headers);

        ResponseEntity<CreateGameResponse> createResponse = restTemplate.postForEntity(
                        "http://localhost:" + port + "/games",
                        requestEntity,
                        CreateGameResponse.class);

        Long gameId1 = createResponse.getBody().getGameId();

        // Create second game
        CreateGameRequest request2 = CreateGameRequest.builder()
                        .gameName("TestGame2")
                        .gameDescription("TestDescription2")
                        .diceType(DiceType.D20)
                        .deckType(null)
                        .winConditionType(WinConditionType.REACH_END)
                        .tiles(tiles)
                        .build();

        HttpEntity<CreateGameRequest> requestEntity2 = new HttpEntity<>(request2, headers);
        ResponseEntity<CreateGameResponse> createResponse2 = restTemplate.postForEntity(
                        "http://localhost:" + port + "/games",
                        requestEntity2,
                        CreateGameResponse.class);

        Long gameId2 = createResponse2.getBody().getGameId();

        // Act: Getting all games (no auth needed - public endpoint)
        ResponseEntity<GetAllGamesResponse> response = restTemplate.getForEntity(
                        "http://localhost:" + port + "/games",
                        GetAllGamesResponse.class);

        // Assert: Should return both games
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getGames());
        assertEquals(2, response.getBody().getTotalCount());
        assertEquals(2, response.getBody().getGames().size());

        // Verify games are in the response
        assertTrue(response.getBody().getGames().stream()
                        .anyMatch(game -> game.getGameId().equals(gameId1)
                                        && game.getGameName().equals("TestGame1")));
        assertTrue(response.getBody().getGames().stream()
                        .anyMatch(game -> game.getGameId().equals(gameId2)
                                        && game.getGameName().equals("TestGame2")));
    }

    @Test
    void createGame_WithValidData_ShouldCreateGame() {
        // Arrange: Valid game creation request with tiles
        List<GameTileDto> tiles = Arrays.asList(
                        GameTileDto.builder().position(0).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(1).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build(),
                        GameTileDto.builder().position(4).actionType(TileActionType.DEFAULT).actionValue(null)
                                        .build());

        CreateGameRequest request = CreateGameRequest.builder()
                        .gameName("TestGame")
                        .gameDescription("TestDescription")
                        .diceType(DiceType.D6)
                        .deckType(DeckType.GAME_OF_LIFE_DECK)
                        .winConditionType(WinConditionType.REACH_END)
                        .tiles(tiles)
                        .build();

        // Act: Making authenticated request
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authToken); // Add JWT token to headers
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateGameRequest> requestEntity = new HttpEntity<>(request, headers);

        ResponseEntity<CreateGameResponse> response = restTemplate.postForEntity(
                        "http://localhost:" + port + "/games",
                        requestEntity,
                        CreateGameResponse.class);

        // Assert: Verify response
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getGameId());
        assertEquals("TestGame", response.getBody().getGameName());

        // Verify game was saved
        assertTrue(gameRepository.findById(response.getBody().getGameId()).isPresent());

        // Verify tiles were saved
        List<GameTileEntity> savedTiles = gameTileRepository
                        .findByGameIdOrderByPosition(response.getBody().getGameId());
        assertEquals(5, savedTiles.size());
    }

}
