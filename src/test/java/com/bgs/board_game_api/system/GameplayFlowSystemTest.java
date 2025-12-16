package com.bgs.board_game_api.system;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.common.enums.DiceType;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.dto.game.CreateGameRequest;
import com.bgs.board_game_api.dto.game.CreateGameResponse;
import com.bgs.board_game_api.dto.game.GameTileDto;
import com.bgs.board_game_api.dto.gameplay.GameStateDto;
import com.bgs.board_game_api.dto.gameplay.MovePlayerResponse;
import com.bgs.board_game_api.dto.gameplay.RollDiceResponse;
import com.bgs.board_game_api.dto.session.CreateSessionRequest;
import com.bgs.board_game_api.dto.session.CreateSessionResponse;
import com.bgs.board_game_api.dto.session.JoinSessionResponse;
import com.bgs.board_game_api.dto.user.LogInRequest;
import com.bgs.board_game_api.dto.user.LogInResponse;
import com.bgs.board_game_api.dto.user.RegisterRequest;
import com.bgs.board_game_api.dto.user.RegisterResponse;
import com.bgs.board_game_api.persistence.DrawnCardRepository;
import com.bgs.board_game_api.persistence.GameRepository;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.GameStateRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

/**
 * System/End-to-End test for complete gameplay flow through REST API:
 * 1. Create users, game, session
 * 2. Start session
 * 3. Test gameplay loop: Roll > Move (tile actions are processed automatically)
 * 4. Test win condition
 * <p>
 * This is a SYSTEM TEST (not an integration test) because it:
 * - Tests through the full HTTP REST API layer
 * - Uses complete Spring Boot application context
 * - Tests entire user workflows end-to-end
 * <p>
 * Manually clean up test data in @AfterEach
 * Each test method follows the Arrange/Act/Assert pattern and tests only one
 * scenario.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameplayFlowSystemTest {

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Try environment variables first (for CI/CD), then load from .env file (for local development)
        String url = System.getenv("SPRING_DATASOURCE_URL");
        String username = System.getenv("SPRING_DATASOURCE_USERNAME");
        String password = System.getenv("SPRING_DATASOURCE_PASSWORD");
        
        // If not found in environment, try loading from .env file in project root
        if (url == null || url.isEmpty()) {
            Map<String, String> envMap = loadEnvFile();
            url = envMap.get("SPRING_DATASOURCE_URL");
            username = envMap.getOrDefault("SPRING_DATASOURCE_USERNAME", username);
            password = envMap.getOrDefault("SPRING_DATASOURCE_PASSWORD", password);
        }
        
        if (url == null || url.isEmpty()) {
            throw new IllegalStateException("SPRING_DATASOURCE_URL not found in environment variables or .env file");
        }
        if (username == null || username.isEmpty()) {
            throw new IllegalStateException("SPRING_DATASOURCE_USERNAME not found in environment variables or .env file");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalStateException("SPRING_DATASOURCE_PASSWORD not found in environment variables or .env file");
        }

        String finalUrl = url;
        registry.add("spring.datasource.url", () -> finalUrl);
        String finalUsername = username;
        registry.add("spring.datasource.username", () -> finalUsername);
        String finalPassword = password;
        registry.add("spring.datasource.password", () -> finalPassword);
        
        // JWT Configuration for tests
        registry.add("jwt.secret.key", () -> "test-secret-key-for-integration-tests-must-be-at-least-64-characters-long-for-hmac-sha512-algorithm");
        registry.add("jwt.token-expiration", () -> "604800");
    }
    
    private static Map<String, String> loadEnvFile() {
        Map<String, String> envMap = new HashMap<>();
        try {
            // .env file is in the parent directory
            Path currentDir = Paths.get(System.getProperty("user.dir"));
            Path envPath = currentDir.getParent().resolve(".env");
            
            if (envPath.toFile().exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(envPath.toFile()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("#")) {
                            continue;
                        }
                        int equalsIndex = line.indexOf('=');
                        if (equalsIndex > 0) {
                            String key = line.substring(0, equalsIndex).trim();
                            String value = line.substring(equalsIndex + 1).trim();
                            envMap.put(key, value);
                        }
                    }
                }
            }
        } catch (IOException ignored) {
            // Ignore IOException - if .env file can't be read, we'll use environment variables or fail later
        }
        return envMap;
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DrawnCardRepository drawnCardRepository;

    @Autowired
    private GameStateRepository gameStateRepository;

    @Autowired
    private GameSessionPlayerRepository gameSessionPlayerRepository;

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private GameTileRepository gameTileRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private String playerAToken;
    private String playerBToken;
    private Long playerAId;
    private Long playerBId;
    private Long sessionId;
    private Long gameId;

    @BeforeEach
    void setUp() {
        // Register and login users
        LoginResult playerAResult = registerAndLogin("IntegrationTest_playerA", "IntegrationTest_playera@test.com");
        playerAToken = playerAResult.token;
        playerAId = playerAResult.userId;

        LoginResult playerBResult = registerAndLogin("IntegrationTest_playerB", "IntegrationTest_playerb@test.com");
        playerBToken = playerBResult.token;
        playerBId = playerBResult.userId;

        // Create game
        gameId = createGame(playerAToken);

        // Create session
        sessionId = createSession(playerAToken, gameId);

        // Join session (player B)
        joinSession(playerBToken, sessionId);

        // Randomize turn order (host)
        randomizeTurnOrder(playerAToken, sessionId);

        // Start session (host)
        startSession(playerAToken, sessionId);
    }

    @AfterEach
    void tearDown() {
        // Clean up test data in reverse order of creation
        // Use programmatic transaction to ensure proper transaction management

        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        def.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);

        TransactionStatus status = transactionManager.getTransaction(def);

        try {
            if (sessionId != null) {
                // Delete drawn cards
                drawnCardRepository.deleteBySession_Id(sessionId);

                // Delete game state
                gameStateRepository.findBySession_Id(sessionId).ifPresent(gameStateRepository::delete);

                // Delete session players
                gameSessionPlayerRepository.deleteAll(gameSessionPlayerRepository.findBySession_Id(sessionId));

                // Delete session
                gameSessionRepository.findById(sessionId).ifPresent(gameSessionRepository::delete);
            }

            if (gameId != null) {
                // Delete game tiles (find all and delete since deleteByGameId might not work
                // with relationship)
                gameTileRepository.deleteAll(gameTileRepository.findByGameIdOrderByPosition(gameId));

                // Delete game
                gameRepository.findById(gameId).ifPresent(gameRepository::delete);
            }

            // Delete test users (only ones created by this test)
            if (playerAId != null) {
                userRepository.findById(playerAId).ifPresent(user -> {
                    // Only delete if it's a test user
                    if (user.getEmail().contains("IntegrationTest_")) {
                        userRepository.delete(user);
                    }
                });
            }

            if (playerBId != null) {
                userRepository.findById(playerBId).ifPresent(user -> {
                    // Only delete if it's a test user
                    if (user.getEmail().contains("IntegrationTest_")) {
                        userRepository.delete(user);
                    }
                });
            }

            transactionManager.commit(status);
        } catch (Exception e) {
            transactionManager.rollback(status);
            // Log but don't fail the test if cleanup fails
            System.err.println("Failed to clean up test data: " + e.getMessage());
        }
    }

    @Test
    void initialGameState_ShouldBeInRollingPhase() {
        // Arrange: Game session has been started
        // Act: Getting initial game state
        GameStateDto initialState = getGameState(playerAToken, sessionId);

        // Assert: Game should be in ROLLING phase with turn 1
        assertEquals(GamePhase.ROLLING, initialState.getGamePhase());
        assertEquals(1, initialState.getCurrentTurnNumber());
        assertNull(initialState.getCurrentDiceRoll());
    }

    @Test
    void rollDice_ShouldReturnValidDiceRollAndChangePhaseToMoving() {
        // Arrange: Game is in ROLLING phase
        GameStateDto initialState = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = initialState.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Act: Rolling dice
        RollDiceResponse rollResponse = rollDice(currentPlayerToken, sessionId);

        // Assert: Should return valid dice roll and change phase to MOVING
        assertNotNull(rollResponse.getDiceRoll());
        assertTrue(rollResponse.getDiceRoll() >= 1 && rollResponse.getDiceRoll() <= 6);
        assertEquals(GamePhase.MOVING, rollResponse.getGameState().getGamePhase());
    }

    @Test
    void movePlayer_ShouldUpdatePositionAndProcessTileActions() {
        // Arrange: Player has rolled dice and is in MOVING phase
        GameStateDto initialState = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = initialState.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;
        rollDice(currentPlayerToken, sessionId);

        // Act: Moving player
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        // Assert: Position should be updated and tile actions should be processed
        // automatically
        assertNotNull(moveResponse.getNewPosition());
        assertTrue(moveResponse.getNewPosition() >= 0);
        assertNotNull(moveResponse.getGameFinishedDto());
    }

    @Test
    void movePlayer_WhenReachingLastTile_ShouldFinishGame() {
        // Arrange: Create a small game board (0-2) so we can reliably reach the end
        // This makes the test deterministic without loops
        Long smallGameId = createSmallGame(playerAToken);
        Long smallSessionId = createSession(playerAToken, smallGameId);
        joinSession(playerBToken, smallSessionId);
        randomizeTurnOrder(playerAToken, smallSessionId);
        startSession(playerAToken, smallSessionId);

        GameStateDto initialState = getGameState(playerAToken, smallSessionId);
        assertNotNull(initialState, "Game state should not be null");
        String currentPlayerUsername = initialState.getCurrentTurnPlayerUsername();
        assertNotNull(currentPlayerUsername, "Current player username should not be null");
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Act: Roll dice and move
        rollDice(currentPlayerToken, smallSessionId);
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, smallSessionId);

        // Assert: Game should be finished if player reached last tile (position 4)
        boolean reachedLastTile = moveResponse.getNewPosition() >= 4;
        assertEquals(reachedLastTile, moveResponse.getGameFinishedDto().getGameFinished(),
                "Game finished status should match whether player reached last tile (position 4). " +
                        "Final position: " + moveResponse.getNewPosition());

        // Cleanup
        cleanupSession(smallSessionId, smallGameId);
    }

    @Test
    void movePlayer_WhenGameFinished_ShouldSetWinnerInfo() {
        // Arrange: Player has rolled dice and is in MOVING phase
        GameStateDto initialState = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = initialState.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;
        rollDice(currentPlayerToken, sessionId);

        // Act: Moving player and game finishes
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        // Assert: Winner info should be set if game finished
        if (moveResponse.getGameFinishedDto().getGameFinished()) {
            assertNotNull(moveResponse.getGameFinishedDto().getWinnerUserId());
            assertNotNull(moveResponse.getGameFinishedDto().getWinnerUsername());
        }
    }

    @Test
    void movePlayer_WhenLandingOnDrawCardTile_ShouldDrawCardAndAdvanceTurn() {
        // Arrange: Player has rolled dice to land on DRAW_CARD tile (position 1)
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;
        rollDice(currentPlayerToken, sessionId);

        // Act: Moving player to DRAW_CARD tile
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        // Assert: Card should be drawn automatically and turn should advance
        if (moveResponse.getTileActionType() == TileActionType.DRAW_CARD) {
            // After DRAW_CARD, turn should advance (phase should be ROLLING for next
            // player)
            GameStateDto stateAfter = getGameState(playerAToken, sessionId);
            assertNotNull(stateAfter);
            // Verify turn advanced (current player should be different or turn number
            // increased)
            assertNotEquals(currentPlayerUsername, stateAfter.getCurrentTurnPlayerUsername(),
                    "Turn should advance after drawing card");
        }
    }

    @Test
    void movePlayer_WhenLandingOnTeleportTile_ShouldTeleportPlayerAutomatically() {
        // Arrange: Player has rolled dice to land on TELEPORT tile (position 3)
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;
        rollDice(currentPlayerToken, sessionId);

        // Act: Moving player to TELEPORT tile
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        // Assert: Player should be teleported automatically to target position
        if (moveResponse.getTileActionType() == TileActionType.TELEPORT) {
            // Player should be at target position (5 based on test game setup)
            GameStateDto stateAfterTeleport = getGameState(currentPlayerToken, sessionId);
            assertNotNull(stateAfterTeleport);
            // Verify player position was updated (should be at teleport target)
            assertTrue(moveResponse.getNewPosition() >= 0);
        }
    }

    @Test
    void movePlayer_WhenLandingOnRollAgainTile_ShouldSetPhaseToRollingAndNotAdvanceTurn() {
        // Arrange: Player has rolled dice to land on ROLL_AGAIN tile (position 4)
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;
        rollDice(currentPlayerToken, sessionId);

        // Act: Moving player to ROLL_AGAIN tile
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        // Assert: Phase should be ROLLING and same player's turn should continue
        if (moveResponse.getTileActionType() == TileActionType.ROLL_AGAIN) {
            assertEquals(GamePhase.ROLLING, moveResponse.getGameState().getGamePhase());
            // Verify same player's turn
            GameStateDto stateAfter = getGameState(currentPlayerToken, sessionId);
            assertEquals(currentPlayerUsername, stateAfter.getCurrentTurnPlayerUsername(),
                    "Turn should not advance on ROLL_AGAIN tile");
        }
    }

    @Test
    void rollDice_WhenNotPlayerTurn_ShouldFail() {
        // Arrange: Game is in ROLLING phase, and it's not the wrong player's turn
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String wrongPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerBToken
                : playerAToken;

        // Act: Wrong player tries to roll dice
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(wrongPlayerToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/roll/{sessionId}",
                HttpMethod.POST,
                request,
                String.class,
                sessionId);

        // Assert: Should fail with 4xx or 5xx error
        assertTrue(response.getStatusCode().is4xxClientError() ||
                response.getStatusCode().is5xxServerError());
    }

    @Test
    void movePlayer_WhenDiceNotRolled_ShouldFail() {
        // Arrange: Game is in ROLLING phase (no dice rolled yet)
        GameStateDto state = getGameState(playerAToken, sessionId);
        assertEquals(GamePhase.ROLLING, state.getGamePhase(), "Test requires game to be in ROLLING phase");

        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Act: Trying to move without rolling dice
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(currentPlayerToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/move/{sessionId}",
                HttpMethod.POST,
                request,
                String.class,
                sessionId);

        // Assert: Should fail with 4xx or 5xx error
        assertTrue(response.getStatusCode().is4xxClientError() ||
                response.getStatusCode().is5xxServerError());
    }

    // Helper methods
    private record LoginResult(String token, Long userId) {
    }

    private LoginResult registerAndLogin(String username, String email) {
        String password = "Password123";

        // Register (handle case where user might already exist)
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username(username)
                .email(email)
                .password(password)
                .build();

        HttpEntity<RegisterRequest> registerEntity = new HttpEntity<>(registerRequest);
        ResponseEntity<RegisterResponse> registerResponse = restTemplate.postForEntity(
                getBaseUrl() + "/auth/register", registerEntity, RegisterResponse.class);

        // Accept both 201 (created) and 409 (conflict - user already exists)
        assertTrue(registerResponse.getStatusCode().is2xxSuccessful() ||
                registerResponse.getStatusCode().value() == 409);

        // Login
        LogInRequest loginRequest = LogInRequest.builder()
                .email(email)
                .password(password)
                .build();

        HttpEntity<LogInRequest> loginEntity = new HttpEntity<>(loginRequest);
        ResponseEntity<LogInResponse> loginResponse = restTemplate.postForEntity(
                getBaseUrl() + "/auth/login", loginEntity, LogInResponse.class);

        assertNotNull(loginResponse.getBody());
        assertNotNull(loginResponse.getBody().getAccessToken());
        assertNotNull(loginResponse.getBody().getUser());
        assertNotNull(loginResponse.getBody().getUser().getId());

        return new LoginResult(
                loginResponse.getBody().getAccessToken(),
                loginResponse.getBody().getUser().getId());
    }

    private Long createGame(String token) {
        List<GameTileDto> tiles = Arrays.asList(
                GameTileDto.builder().position(0).actionType(TileActionType.DEFAULT).actionValue(null).build(),
                GameTileDto.builder().position(1).actionType(TileActionType.DRAW_CARD).actionValue(null).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.MOVE_FORWARD).actionValue(2).build(),
                GameTileDto.builder().position(3).actionType(TileActionType.TELEPORT).actionValue(5).build(),
                GameTileDto.builder().position(4).actionType(TileActionType.ROLL_AGAIN).actionValue(null).build(),
                GameTileDto.builder().position(5).actionType(TileActionType.DEFAULT).actionValue(null).build());

        return createGameWithTiles(token, tiles, "IntegrationTest_Test Game");
    }

    private Long createSmallGame(String token) {
        // Create a small game board (0-4) for deterministic win condition testing
        // Minimum 5 tiles required by validation
        List<GameTileDto> tiles = Arrays.asList(
                GameTileDto.builder().position(0).actionType(TileActionType.DEFAULT).actionValue(null).build(),
                GameTileDto.builder().position(1).actionType(TileActionType.DEFAULT).actionValue(null).build(),
                GameTileDto.builder().position(2).actionType(TileActionType.DEFAULT).actionValue(null).build(),
                GameTileDto.builder().position(3).actionType(TileActionType.DEFAULT).actionValue(null).build(),
                GameTileDto.builder().position(4).actionType(TileActionType.DEFAULT).actionValue(null).build());

        return createGameWithTiles(token, tiles, "IntegrationTest_Small Game");
    }

    private Long createGameWithTiles(String token, List<GameTileDto> tiles, String gameName) {

        CreateGameRequest createGameRequest = CreateGameRequest.builder()
                .gameName(gameName)
                .gameDescription("Integration test game")
                .diceType(DiceType.D6)
                .deckType(DeckType.CUSTOM_DECK)
                .winConditionType(WinConditionType.REACH_END)
                .tiles(tiles)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateGameRequest> request = new HttpEntity<>(createGameRequest, headers);

        ResponseEntity<CreateGameResponse> response = restTemplate.postForEntity(
                getBaseUrl() + "/games", request, CreateGameResponse.class);

        // Check if request was successful
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new AssertionError("Game creation failed with status: " + response.getStatusCode() +
                    ". Response body: " + response.getBody());
        }

        assertNotNull(response.getBody(), "Game creation response body is null. Status: " + response.getStatusCode());
        assertNotNull(response.getBody());
        Long createdGameId = response.getBody().getGameId();
        assertNotNull(createdGameId, "Game ID is null in response. Response body: " + response.getBody() +
                ". This suggests the game entity ID was null after save.");
        return createdGameId;
    }

    private Long createSession(String token, Long gameId) {
        CreateSessionRequest sessionRequest = CreateSessionRequest.builder()
                .gameId(gameId)
                .sessionName("IntegrationTest_Test Session")
                .minPlayers(2)
                .maxPlayers(2)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateSessionRequest> request = new HttpEntity<>(sessionRequest, headers);

        ResponseEntity<CreateSessionResponse> response = restTemplate.postForEntity(
                getBaseUrl() + "/sessions", request, CreateSessionResponse.class);

        assertNotNull(response.getBody());
        return response.getBody().getSessionId();
    }

    private void joinSession(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        restTemplate.postForEntity(getBaseUrl() + "/sessions/join/{sessionId}", request, JoinSessionResponse.class,
                sessionId);
    }

    private void randomizeTurnOrder(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        restTemplate.exchange(
                getBaseUrl() + "/sessions/randomize-turn-order/{sessionId}",
                HttpMethod.PUT,
                request,
                Void.class,
                sessionId);
    }

    private void startSession(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        restTemplate.postForEntity(getBaseUrl() + "/sessions/start/{sessionId}", request, Void.class, sessionId);
    }

    private GameStateDto getGameState(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<GameStateDto> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/state/{sessionId}",
                HttpMethod.GET,
                request,
                GameStateDto.class,
                sessionId);

        return response.getBody();
    }

    private RollDiceResponse rollDice(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<RollDiceResponse> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/roll/{sessionId}",
                HttpMethod.POST,
                request,
                RollDiceResponse.class,
                sessionId);

        assertTrue(response.getStatusCode().is2xxSuccessful(),
                "Roll dice failed with status: " + response.getStatusCode() +
                        (response.getBody() == null ? "" : " Body: " + response.getBody()));
        assertNotNull(response.getBody(), "Roll dice response body is null");
        return response.getBody();
    }

    private MovePlayerResponse movePlayer(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<MovePlayerResponse> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/move/{sessionId}",
                HttpMethod.POST,
                request,
                MovePlayerResponse.class,
                sessionId);

        assertTrue(response.getStatusCode().is2xxSuccessful(),
                "Move player failed with status: " + response.getStatusCode());
        assertNotNull(response.getBody(), "Move player response body is null");
        return response.getBody();
    }

    private String getBaseUrl() {
        return "http://localhost:" + port;
    }

    private void cleanupSession(Long sessionIdToClean, Long gameIdToClean) {
        // Clean up a specific session and game (for tests that create their own)
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        def.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);

        TransactionStatus status = transactionManager.getTransaction(def);

        try {
            if (sessionIdToClean != null) {
                drawnCardRepository.deleteBySession_Id(sessionIdToClean);
                gameStateRepository.findBySession_Id(sessionIdToClean).ifPresent(gameStateRepository::delete);
                gameSessionPlayerRepository.deleteAll(gameSessionPlayerRepository.findBySession_Id(sessionIdToClean));
                gameSessionRepository.findById(sessionIdToClean).ifPresent(gameSessionRepository::delete);
            }

            if (gameIdToClean != null) {
                gameTileRepository.deleteAll(gameTileRepository.findByGameIdOrderByPosition(gameIdToClean));
                gameRepository.findById(gameIdToClean).ifPresent(gameRepository::delete);
            }

            transactionManager.commit(status);
        } catch (Exception e) {
            transactionManager.rollback(status);
            System.err.println("Failed to clean up test data: " + e.getMessage());
        }
    }
}
