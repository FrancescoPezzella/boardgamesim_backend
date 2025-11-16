package com.bgs.board_game_api.integration;

import com.bgs.board_game_api.business.game.GameplayService;
import com.bgs.board_game_api.common.enums.*;
import com.bgs.board_game_api.dto.gameplay.GameStateDto;
import com.bgs.board_game_api.dto.gameplay.MovePlayerResponse;
import com.bgs.board_game_api.dto.gameplay.RollDiceResponse;
import com.bgs.board_game_api.persistence.*;
import com.bgs.board_game_api.persistence.entity.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This is a TRUE integration test because it:
 * - Tests Service + Repository interactions directly (no HTTP/REST layer)
 * - Uses real database (H2 in-memory for tests)
 * - Tests 2-3 components working together
 * - No mocking of core dependencies
 * - Fast execution compared to system tests
 * <p>
 * Focus: Tests GameplayService + Repository + Entity interactions
 */
@SpringBootTest
@ActiveProfiles("test")
class GameplayServiceIntegrationTest {

    @Autowired
    private GameplayService gameplayService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameTileRepository gameTileRepository;

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private GameSessionPlayerRepository playerRepository;

    @Autowired
    private GameStateRepository gameStateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeckRepository deckRepository;

    private UserEntity testUser;
    private GameEntity testGame;
    private GameSessionPlayerEntity testPlayer;
    private GameStateEntity testGameState;
    private Long sessionId;

    @BeforeEach
    @Transactional
    void setUp() {
        // Create test user
        testUser = UserEntity.builder()
                .username("IntegrationTestUser")
                .email("integration@test.com")
                .password("hashedPassword")
                .build();
        testUser = userRepository.save(testUser);

        // Create test deck
        DeckEntity deck = DeckEntity.builder()
                .deckType(DeckType.CUSTOM_DECK)
                .displayName("Test Deck")
                .build();
        deck = deckRepository.save(deck);

        // Create test game with tiles
        testGame = GameEntity.builder()
                .gameName("Integration Test Game")
                .description("Test game for integration testing")
                .creator(testUser)
                .diceType(DiceType.D6)
                .deck(deck)
                .winConditionType(WinConditionType.REACH_END)
                .build();
        testGame = gameRepository.save(testGame);

        // Create game tiles
        List<GameTileEntity> tiles = Arrays.asList(
                GameTileEntity.builder().game(testGame).position(0).actionType(TileActionType.DEFAULT).build(),
                GameTileEntity.builder().game(testGame).position(1).actionType(TileActionType.MOVE_FORWARD)
                        .actionValue(2).build(),
                GameTileEntity.builder().game(testGame).position(2).actionType(TileActionType.DEFAULT).build(),
                GameTileEntity.builder().game(testGame).position(3).actionType(TileActionType.TELEPORT).actionValue(5)
                        .build(),
                GameTileEntity.builder().game(testGame).position(4).actionType(TileActionType.DEFAULT).build(),
                GameTileEntity.builder().game(testGame).position(5).actionType(TileActionType.DEFAULT).build());
        gameTileRepository.saveAll(tiles);

        // Create test session
        GameSessionEntity testSession = GameSessionEntity.builder()
                .game(testGame)
                .host(testUser)
                .sessionName("Integration Test Session")
                .status(GameStatus.IN_PROGRESS)
                .minPlayers(1)
                .maxPlayers(4)
                .build();
        testSession = gameSessionRepository.save(testSession);
        sessionId = testSession.getId();

        // Create test player
        testPlayer = GameSessionPlayerEntity.builder()
                .session(testSession)
                .user(testUser)
                .currentTilePosition(0)
                .playerOrder(1)
                .build();
        testPlayer = playerRepository.save(testPlayer);

        // Create game state
        testGameState = GameStateEntity.builder()
                .session(testSession)
                .currentTurnPlayer(testPlayer)
                .currentTurnNumber(1)
                .gamePhase(GamePhase.ROLLING)
                .currentDiceRoll(null)
                .build();
        testGameState = gameStateRepository.save(testGameState);
    }

    @AfterEach
    @Transactional
    void tearDown() {
        // Clean up in reverse order
        if (sessionId != null) {
            gameStateRepository.findBySession_Id(sessionId).ifPresent(gameStateRepository::delete);
            playerRepository.deleteAll(playerRepository.findBySession_Id(sessionId));
            gameSessionRepository.findById(sessionId).ifPresent(gameSessionRepository::delete);
        }
        if (testGame != null) {
            gameTileRepository.deleteAll(gameTileRepository.findByGameIdOrderByPosition(testGame.getId()));
            gameRepository.findById(testGame.getId()).ifPresent(gameRepository::delete);
        }
        if (testUser != null) {
            userRepository.findById(testUser.getId()).ifPresent(userRepository::delete);
        }
    }

    @Test
    @Transactional
    void rollDice_ShouldUpdateGameStatePhase() {
        // Given: Game is in ROLLING phase
        assertEquals(GamePhase.ROLLING, testGameState.getGamePhase());
        assertNull(testGameState.getCurrentDiceRoll());

        // When: Rolling dice through service
        RollDiceResponse response = gameplayService.rollDice(sessionId);

        // Then: Game state should be updated to MOVING phase
        GameStateEntity updatedState = gameStateRepository.findBySession_Id(sessionId)
                .orElseThrow();
        assertEquals(GamePhase.MOVING, updatedState.getGamePhase());
        assertNotNull(updatedState.getCurrentDiceRoll());
        assertTrue(updatedState.getCurrentDiceRoll() >= 1 && updatedState.getCurrentDiceRoll() <= 6);

        // Response should match
        assertEquals(GamePhase.MOVING, response.getGameState().getGamePhase());
        assertNotNull(response.getDiceRoll());
    }

    @Test
    @Transactional
    void movePlayer_ShouldUpdatePlayerPosition() {
        // Given: Player has rolled dice (set dice roll manually for test)
        testGameState.setCurrentDiceRoll(3);
        testGameState.setGamePhase(GamePhase.MOVING);
        gameStateRepository.save(testGameState);

        int initialPosition = testPlayer.getCurrentTilePosition();
        assertEquals(0, initialPosition);

        // When: Moving player through service
        MovePlayerResponse response = gameplayService.movePlayer(sessionId);

        // Then: Player position should be updated in database
        GameSessionPlayerEntity updatedPlayer = playerRepository.findById(testPlayer.getId())
                .orElseThrow();
        assertEquals(initialPosition + 3, updatedPlayer.getCurrentTilePosition());

        // Response should match
        assertEquals(initialPosition + 3, response.getNewPosition());
    }

    @Test
    @Transactional
    void movePlayer_WithTileAction_ShouldProcessActionAndUpdatePosition() {
        // Given: Player at position 1 (MOVE_FORWARD tile with value 2)
        testPlayer.setCurrentTilePosition(1);
        playerRepository.save(testPlayer);

        testGameState.setCurrentDiceRoll(1); // Roll 1 to land on position 1
        testGameState.setGamePhase(GamePhase.MOVING);
        gameStateRepository.save(testGameState);

        // When: Moving player (should trigger MOVE_FORWARD action)
        MovePlayerResponse response = gameplayService.movePlayer(sessionId);

        // Then: Player should be moved forward by tile action value (1 + 1 dice + 2
        // forward = 4)
        GameSessionPlayerEntity updatedPlayer = playerRepository.findById(testPlayer.getId())
                .orElseThrow();
        assertEquals(4, updatedPlayer.getCurrentTilePosition());
        assertEquals(TileActionType.MOVE_FORWARD, response.getTileActionType());
    }

    @Test
    @Transactional
    void movePlayer_WithTeleportTile_ShouldTeleportPlayer() {
        // Given: Player at position 3 (TELEPORT tile to position 5)
        testPlayer.setCurrentTilePosition(3);
        playerRepository.save(testPlayer);

        testGameState.setCurrentDiceRoll(0); // No dice movement, just test teleport
        testGameState.setGamePhase(GamePhase.MOVING);
        gameStateRepository.save(testGameState);

        // When: Moving player (should trigger TELEPORT action)
        MovePlayerResponse response = gameplayService.movePlayer(sessionId);

        // Then: Player should be teleported to position 5
        GameSessionPlayerEntity updatedPlayer = playerRepository.findById(testPlayer.getId())
                .orElseThrow();
        assertEquals(5, updatedPlayer.getCurrentTilePosition());
        assertEquals(TileActionType.TELEPORT, response.getTileActionType());
    }

    @Test
    @Transactional
    void movePlayer_WhenReachingLastTile_ShouldFinishGame() {
        // Given: Player at position 4, dice roll 1 (will reach position 5, last tile)
        testPlayer.setCurrentTilePosition(4);
        playerRepository.save(testPlayer);

        testGameState.setCurrentDiceRoll(1);
        testGameState.setGamePhase(GamePhase.MOVING);
        gameStateRepository.save(testGameState);

        // When: Moving player to last tile
        MovePlayerResponse response = gameplayService.movePlayer(sessionId);

        // Then: Game should be finished
        GameSessionEntity updatedSession = gameSessionRepository.findById(sessionId)
                .orElseThrow();
        assertEquals(GameStatus.FINISHED, updatedSession.getStatus());
        assertTrue(response.getGameFinishedDto().getGameFinished());
        assertNotNull(response.getGameFinishedDto().getWinnerUserId());
    }

    @Test
    @Transactional
    void getGameState_ShouldReturnCurrentGameState() {
        // Given: Game state exists
        assertNotNull(testGameState);

        // When: Getting game state through service
        GameStateDto state = gameplayService.getGameState(sessionId);

        // Then: Should return correct state
        assertNotNull(state);
        assertEquals(GamePhase.ROLLING, state.getGamePhase());
        assertEquals(1, state.getCurrentTurnNumber());
        assertEquals(testUser.getUsername(), state.getCurrentTurnPlayerUsername());
    }
}
