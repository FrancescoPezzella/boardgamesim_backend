package com.bgs.board_game_api.business.game;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.DiceRoller;
import com.bgs.board_game_api.business.game.util.GameBoardHelper;
import com.bgs.board_game_api.business.game.util.GameContext;
import com.bgs.board_game_api.business.game.util.GameplayMessageBuilder;
import com.bgs.board_game_api.business.game.util.GameStateValidator;
import com.bgs.board_game_api.business.game.util.GameStateWebSocketBroadcaster;
import com.bgs.board_game_api.business.game.util.TileActionResolver;
import com.bgs.board_game_api.business.game.util.TurnAdvancer;
import com.bgs.board_game_api.business.game.util.WinConditionHandler;
import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.common.enums.DiceType;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.common.exception.GameStateNotFoundException;
import com.bgs.board_game_api.dto.gameplay.*;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameStateRepository;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameplayServiceImplTest {

        @Mock
        private GameStateValidator gameStateValidator;
        @Mock
        private DiceRoller diceRoller;
        @Mock
        private GameBoardHelper gameBoardHelper;
        @Mock
        private WinConditionHandler winConditionHandler;
        @Mock
        private TurnAdvancer turnAdvancer;
        @Mock
        private TileActionResolver tileActionResolver;
        @Mock
        private GameplayMessageBuilder gameplayMessageBuilder;
        @Mock
        private GameStateRepository gameStateRepository;
        @Mock
        private GameSessionPlayerRepository playerRepository;
        @Mock
        private GameStateWebSocketBroadcaster gameStateWebSocketBroadcaster;

        @InjectMocks
        private GameplayServiceImpl gameplayService;

        private GameSessionEntity testSession;
        private GameStateEntity testGameState;
        private GameSessionPlayerEntity currentPlayer;
    private UserEntity testUser;

        @BeforeEach
        void setUp() {
                testUser = UserEntity.builder()
                                .id(1L)
                                .username("player1")
                                .email("player1@test.com")
                                .build();

                DeckEntity testDeck = DeckEntity.builder()
                                .id(1L)
                                .deckType(DeckType.CUSTOM_DECK)
                                .displayName("Custom Deck")
                                .build();

            GameEntity testGame = GameEntity.builder()
                    .id(1L)
                    .gameName("Test Game")
                    .diceType(DiceType.D6)
                    .deck(testDeck)
                    .build();

                testSession = GameSessionEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .status(GameStatus.IN_PROGRESS)
                                .build();

                currentPlayer = GameSessionPlayerEntity.builder()
                                .id(1L)
                                .session(testSession)
                                .user(testUser)
                                .currentTilePosition(0)
                                .build();

                testGameState = GameStateEntity.builder()
                                .id(1L)
                                .session(testSession)
                                .currentTurnPlayer(currentPlayer)
                                .currentTurnNumber(1)
                                .gamePhase(GamePhase.ROLLING)
                                .build();
        }

        @Test
        void rollDice_ShouldRollAndUpdateGameState() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING)).thenReturn(context);
                when(diceRoller.rollDice(DiceType.D6)).thenReturn(4);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doNothing().when(gameStateWebSocketBroadcaster).broadcastGameStateUpdate(eq(1L), any(GameStateEntity.class), anyString());

                // Act
                RollDiceResponse response = gameplayService.rollDice(1L);

                // Assert
                assertNotNull(response);
                assertEquals(4, response.getDiceRoll());
                assertEquals(4, testGameState.getCurrentDiceRoll());
                assertEquals(GamePhase.MOVING, testGameState.getGamePhase());
                assertNotNull(response.getGameFinishedDto());
                assertFalse(response.getGameFinishedDto().getGameFinished());
                verify(diceRoller).rollDice(DiceType.D6);
                verify(gameStateRepository).save(testGameState);
        }

        @Test
        void movePlayer_ShouldMovePlayerAndCheckTile() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(3);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 3, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                when(tileActionResolver.resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(3), anyList()))
                                .thenReturn(new TileActionResolver.ActionResolutionResult(TileActionType.DEFAULT));
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 3");
                doNothing().when(gameStateWebSocketBroadcaster).broadcastGameStateUpdate(eq(1L), any(GameStateEntity.class), anyString());

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(3, response.getNewPosition());
                assertEquals(3, currentPlayer.getCurrentTilePosition());
                assertEquals("Moved to Tile 0 > Moved to Tile 3", response.getMessage());
                assertNotNull(response.getGameFinishedDto());
                assertFalse(response.getGameFinishedDto().getGameFinished());
                verify(winConditionHandler).checkAndHandleWinCondition(testSession, currentPlayer, 3, 9);
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenDiceNotRolled_ShouldThrowException() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(null); // No dice roll
                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);

                // Act & Assert
                IllegalStateException exception = assertThrows(IllegalStateException.class,
                                () -> gameplayService.movePlayer(1L));
                assertEquals("Must roll dice before moving", exception.getMessage());
        }

        @Test
        void movePlayer_WhenWinsGame_ShouldFinishGame() {
                // Arrange
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(8);

                // Create a finished session with winner (winConditionHandler updates the
                // session)
                testSession.setStatus(GameStatus.FINISHED);
                testSession.setWinner(testUser);
                GameContext context = new GameContext(testSession, testGameState);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 9, 9))
                                .thenReturn(true);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response.getGameFinishedDto());
                assertTrue(response.getGameFinishedDto().getGameFinished());
                assertEquals(testUser.getId(), response.getGameFinishedDto().getWinnerUserId());
                assertEquals("player1", response.getGameFinishedDto().getWinnerUsername());
        }

        @Test
        void movePlayer_WhenLandingOnTeleportTile_ShouldTeleportPlayer() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(3);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 3, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(7); // Add teleport target
                        currentPlayer.setCurrentTilePosition(7);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.TELEPORT);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(3), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 7");
                doNothing().when(gameStateWebSocketBroadcaster).broadcastGameStateUpdate(eq(1L), any(GameStateEntity.class), anyString());

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(7, currentPlayer.getCurrentTilePosition());
                assertEquals(7, response.getNewPosition());
                assertEquals(TileActionType.TELEPORT, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 7", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnDrawCardTile_ShouldDrawCardAndAdvanceTurn() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 5, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                when(tileActionResolver.resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(5), anyList()))
                                .thenReturn(new TileActionResolver.ActionResolutionResult(TileActionType.DRAW_CARD,
                                                "drink water"));
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), eq("drink water")))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 5 - Card: drink water");
                doNothing().when(gameStateWebSocketBroadcaster).broadcastGameStateUpdate(eq(1L), any(GameStateEntity.class), anyString());

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(5, response.getNewPosition());
                assertEquals(TileActionType.DRAW_CARD, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 5 - Card: drink water", response.getMessage());
                // DRAW_CARD already advances turn in TileActionResolver, so GameplayServiceImpl should not call it again
                verify(turnAdvancer, never()).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnRollAgainTile_ShouldSetPhaseToRolling() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(4);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 4, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        GameStateEntity gameState = invocation.getArgument(1);
                        gameState.setGamePhase(GamePhase.ROLLING);
                        gameState.setCurrentDiceRoll(null);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.ROLL_AGAIN);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(4), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 4");

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(4, response.getNewPosition());
                assertEquals(TileActionType.ROLL_AGAIN, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 4", response.getMessage());
                assertEquals(GamePhase.ROLLING, testGameState.getGamePhase());
                assertNull(testGameState.getCurrentDiceRoll());
                verify(turnAdvancer, never()).advanceTurn(any(), any());
        }

        @Test
        void movePlayer_WhenLandingOnMoveForwardTile_ShouldMoveForward() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(2);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 2, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(5); // Add move forward target
                        currentPlayer.setCurrentTilePosition(5);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_FORWARD);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(2), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 5");

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(5, currentPlayer.getCurrentTilePosition());
                assertEquals(5, response.getNewPosition());
                assertEquals(TileActionType.MOVE_FORWARD, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 5", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnMoveBackTile_ShouldMoveBack() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 5, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(3); // Add move back target
                currentPlayer.setCurrentTilePosition(3);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_BACK);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(5), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 3");

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(3, currentPlayer.getCurrentTilePosition());
                assertEquals(3, response.getNewPosition());
                assertEquals(TileActionType.MOVE_BACK, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 3", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnMoveForwardTileWithNullActionValue_ShouldDefaultTo1() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(2);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 2, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(3); // Add move forward target (2 + 1 default)
                        currentPlayer.setCurrentTilePosition(3);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_FORWARD);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(2), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 3");

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(3, currentPlayer.getCurrentTilePosition()); // 2 + 1 (default)
                assertEquals(3, response.getNewPosition());
                assertEquals(TileActionType.MOVE_FORWARD, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 3", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnMoveBackTileWithNullActionValue_ShouldDefaultTo1() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 5, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(4); // Add move back target (5 - 1 default)
                        currentPlayer.setCurrentTilePosition(4);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_BACK);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(5), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 4");

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(4, currentPlayer.getCurrentTilePosition()); // 5 - 1 (default)
                assertEquals(4, response.getNewPosition());
                assertEquals(TileActionType.MOVE_BACK, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 4", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnTeleportTileWithNullActionValue_ShouldDefaultTo1() {
                // Arrange
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(3);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(testSession, currentPlayer, 3, 9))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(1); // Add teleport target (default to 1)
                        currentPlayer.setCurrentTilePosition(1);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.TELEPORT);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(3), anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 1");

                // Act
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Assert
                assertNotNull(response);
                assertEquals(1, currentPlayer.getCurrentTilePosition()); // Default to 1
                assertEquals(1, response.getNewPosition());
                assertEquals(TileActionType.TELEPORT, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 1", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void getGameState_ShouldReturnGameState() {
                // Arrange
                when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.of(testGameState));

                // Act
                GameStateDto result = gameplayService.getGameState(1L);

                // Assert
                assertNotNull(result);
                assertEquals(1L, result.getSessionId());
                assertEquals(1L, result.getCurrentTurnPlayerId());
        }

        @Test
        void getGameState_WhenNotFound_ShouldThrowException() {
                // Arrange
                when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.empty());

                // Act & Assert
                GameStateNotFoundException exception = assertThrows(GameStateNotFoundException.class,
                                () -> gameplayService.getGameState(1L));
                assertEquals("Game state not found for session: 1", exception.getMessage());
                assertEquals(1L, exception.getSessionId());
        }
}
