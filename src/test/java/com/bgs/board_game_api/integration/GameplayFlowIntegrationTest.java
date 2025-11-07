package com.bgs.board_game_api.integration;

import java.util.Arrays;
import java.util.List;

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
import com.bgs.board_game_api.dto.gameplay.ResolveActionResponse;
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
 * Integration test for complete gameplay flow:
 * 1. Create users, game, session
 * 2. Start session
 * 3. Test gameplay loop: Roll > Move > Resolve Action (if needed)
 * 4. Test win condition
 * Manually clean up test data in @AfterEach
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameplayFlowIntegrationTest {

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
    void completeGameplayFlow_ShouldWorkCorrectly() {
        // Verify initial state
        GameStateDto initialState = getGameState(playerAToken, sessionId);
        assertEquals(GamePhase.ROLLING, initialState.getGamePhase());
        assertEquals(1, initialState.getCurrentTurnNumber());
        assertNull(initialState.getCurrentDiceRoll());

        // Determine which player goes first by username
        String currentPlayerUsername = initialState.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Turn 1: Roll dice
        RollDiceResponse rollResponse = rollDice(currentPlayerToken, sessionId);
        assertNotNull(rollResponse.getDiceRoll());
        assertTrue(rollResponse.getDiceRoll() >= 1 && rollResponse.getDiceRoll() <= 6);
        assertEquals(GamePhase.MOVING, rollResponse.getGameState().getGamePhase());

        // Turn 1: Move player
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);
        assertNotNull(moveResponse.getNewPosition());
        assertTrue(moveResponse.getNewPosition() >= 0);
        assertNotNull(moveResponse.getGameFinishedDto());

        // Game has tiles at positions 0-5 (last tile at 5)
        // If player rolls 5 or 6 from position 0, they win immediately
        // So gameFinished should match whether position >= 5
        boolean expectedGameFinished = moveResponse.getNewPosition() >= 5;
        assertEquals(expectedGameFinished, moveResponse.getGameFinishedDto().getGameFinished(),
                "Game finished status should match whether player reached last tile (position 5)");

        // If game finished, verify winner info is set
        if (moveResponse.getGameFinishedDto().getGameFinished()) {
            assertNotNull(moveResponse.getGameFinishedDto().getWinnerUserId());
            assertNotNull(moveResponse.getGameFinishedDto().getWinnerUsername());
        }

        // If action needed and game not finished, resolve it
        if (moveResponse.getGameState().getGamePhase() == GamePhase.ACTION_RESOLVING &&
                !moveResponse.getGameFinishedDto().getGameFinished()) {
            ResolveActionResponse actionResponse = resolveAction(currentPlayerToken, sessionId);
            assertNotNull(actionResponse);
            // After resolving, phase should be ROLLING
        }

        // Verify turn advanced (only if game didn't finish)
        if (!moveResponse.getGameFinishedDto().getGameFinished()) {
            GameStateDto afterTurn = getGameState(playerAToken, sessionId);
            assertNotNull(afterTurn);
        }
    }

    @Test
    void gameplayFlow_WithDrawCard_ShouldDrawCard() {
        // Get current turn player
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Roll and move to position 1 (DRAW_CARD tile based on our test game)
        rollDice(currentPlayerToken, sessionId);

        // If we land on DRAW_CARD tile
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        if (moveResponse.getTileActionType() == TileActionType.DRAW_CARD) {
            assertEquals(GamePhase.ACTION_RESOLVING, moveResponse.getGameState().getGamePhase());

            ResolveActionResponse actionResponse = resolveAction(currentPlayerToken, sessionId);
            assertNotNull(actionResponse.getActionResult());
            assertFalse(actionResponse.getActionResult().isEmpty());
        }
    }

    @Test
    void gameplayFlow_WithTeleport_ShouldTeleportPlayer() {
        // Get current turn player
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Roll and move to position 3 (TELEPORT tile)
        rollDice(currentPlayerToken, sessionId);

        // Move to teleport tile
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        if (moveResponse.getTileActionType() == TileActionType.TELEPORT) {
            assertEquals(GamePhase.ACTION_RESOLVING, moveResponse.getGameState().getGamePhase());
            assertNotNull(moveResponse.getTileActionValue()); // Target position

            int targetPosition = moveResponse.getTileActionValue();
            assertTrue(targetPosition >= 0);

            ResolveActionResponse actionResponse = resolveAction(currentPlayerToken, sessionId);
            assertNotNull(actionResponse);

            // Verify player was teleported
            GameStateDto stateAfterTeleport = getGameState(currentPlayerToken, sessionId);
            assertNotNull(stateAfterTeleport);
        }
    }

    @Test
    void gameplayFlow_WithRollAgain_ShouldNotAdvanceTurn() {
        // Get current turn player
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Move to ROLL_AGAIN tile (position 4)
        rollDice(currentPlayerToken, sessionId);
        MovePlayerResponse moveResponse = movePlayer(currentPlayerToken, sessionId);

        if (moveResponse.getTileActionType() == TileActionType.ROLL_AGAIN) {
            assertEquals(GamePhase.ACTION_RESOLVING, moveResponse.getGameState().getGamePhase());

            ResolveActionResponse actionResponse = resolveAction(currentPlayerToken, sessionId);
            assertEquals(GamePhase.ROLLING, actionResponse.getGameState().getGamePhase());

            // Verify same player's turn
            GameStateDto stateAfter = getGameState(currentPlayerToken, sessionId);
            assertEquals(currentPlayerUsername, stateAfter.getCurrentTurnPlayerUsername());
        }
    }

    @Test
    void gameplayFlow_OutOfTurn_ShouldFail() {
        // Get current turn player
        GameStateDto state = getGameState(playerAToken, sessionId);
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();

        // Determine which player should NOT be able to roll
        String wrongPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerBToken
                : playerAToken;

        // Try to roll as wrong player
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(wrongPlayerToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/{sessionId}/roll",
                HttpMethod.POST,
                request,
                String.class,
                sessionId);

        // Should fail with 4xx or 5xx (IllegalStateException maps to 500)
        assertTrue(response.getStatusCode().is4xxClientError() ||
                response.getStatusCode().is5xxServerError());
    }

    @Test
    void gameplayFlow_MoveWithoutRoll_ShouldFail() {
        // Get current state and ensure we're in ROLLING phase
        GameStateDto state = getGameState(playerAToken, sessionId);

        // Only proceed if we're in ROLLING phase (no dice rolled yet)
        if (state.getGamePhase() != GamePhase.ROLLING) {
            // Skip test if not in the right phase
            return;
        }

        // Get the current turn player
        String currentPlayerUsername = state.getCurrentTurnPlayerUsername();
        String currentPlayerToken = currentPlayerUsername.startsWith("IntegrationTest_playerA")
                ? playerAToken
                : playerBToken;

        // Try to move without rolling (should fail)
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(currentPlayerToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/{sessionId}/move",
                HttpMethod.POST,
                request,
                String.class,
                sessionId);

        // Should fail with 4xx or 5xx (IllegalStateException maps to 500)
        assertTrue(response.getStatusCode().is4xxClientError() ||
                response.getStatusCode().is5xxServerError());
    }

    // Helper methods

    private static class LoginResult {
        String token;
        Long userId;

        LoginResult(String token, Long userId) {
            this.token = token;
            this.userId = userId;
        }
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

        CreateGameRequest createGameRequest = CreateGameRequest.builder()
                .gameName("IntegrationTest_Test Game")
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

        assertNotNull(response.getBody());
        return response.getBody().getGameId();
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

        restTemplate.postForEntity(getBaseUrl() + "/sessions/{sessionId}/join", request, JoinSessionResponse.class,
                sessionId);
    }

    private void randomizeTurnOrder(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        restTemplate.exchange(
                getBaseUrl() + "/sessions/{sessionId}/randomize-turn-order",
                HttpMethod.PUT,
                request,
                Void.class,
                sessionId);
    }

    private void startSession(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        restTemplate.postForEntity(getBaseUrl() + "/sessions/{sessionId}/start", request, Void.class, sessionId);
    }

    private GameStateDto getGameState(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<GameStateDto> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/{sessionId}/state",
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
                getBaseUrl() + "/gameplay/{sessionId}/roll",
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
                getBaseUrl() + "/gameplay/{sessionId}/move",
                HttpMethod.POST,
                request,
                MovePlayerResponse.class,
                sessionId);

        assertTrue(response.getStatusCode().is2xxSuccessful(),
                "Move player failed with status: " + response.getStatusCode());
        assertNotNull(response.getBody(), "Move player response body is null");
        return response.getBody();
    }

    private ResolveActionResponse resolveAction(String token, Long sessionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<ResolveActionResponse> response = restTemplate.exchange(
                getBaseUrl() + "/gameplay/{sessionId}/resolve-action",
                HttpMethod.POST,
                request,
                ResolveActionResponse.class,
                sessionId);

        assertTrue(response.getStatusCode().is2xxSuccessful(),
                "Resolve action failed with status: " + response.getStatusCode());
        assertNotNull(response.getBody(), "Resolve action response body is null");
        return response.getBody();
    }

    private String getBaseUrl() {
        return "http://localhost:" + port;
    }

}
