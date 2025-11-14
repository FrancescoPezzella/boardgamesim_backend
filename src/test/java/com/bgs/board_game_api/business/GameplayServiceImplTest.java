package com.bgs.board_game_api.business;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.GameplayServiceImpl;
import com.bgs.board_game_api.business.game.util.DiceRoller;
import com.bgs.board_game_api.business.game.util.GameBoardHelper;
import com.bgs.board_game_api.business.game.util.GameContext;
import com.bgs.board_game_api.business.game.util.GameplayMessageBuilder;
import com.bgs.board_game_api.business.game.util.GameStateValidator;
import com.bgs.board_game_api.business.game.util.TileActionResolver;
import com.bgs.board_game_api.business.game.util.TurnAdvancer;
import com.bgs.board_game_api.business.game.util.WinConditionHandler;
import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.common.enums.DiceType;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.dto.gameplay.*;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameStateRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.DeckEntity;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
        private GameTileRepository tileRepository;

        @InjectMocks
        private GameplayServiceImpl gameplayService;

        private GameSessionEntity testSession;
        private GameStateEntity testGameState;
        private GameSessionPlayerEntity currentPlayer;
        private GameEntity testGame;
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

                testGame = GameEntity.builder()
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
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ROLLING)).thenReturn(context);
                when(diceRoller.rollDice(DiceType.D6)).thenReturn(4);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);

                // When
                RollDiceResponse response = gameplayService.rollDice(1L);

                // Then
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
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(3);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(3), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                when(tileActionResolver.resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(3),
                                anyList()))
                                .thenReturn(new TileActionResolver.ActionResolutionResult(TileActionType.DEFAULT));
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 3");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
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
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(null); // No dice roll
                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);

                // When & Then
                IllegalStateException exception = assertThrows(IllegalStateException.class,
                                () -> gameplayService.movePlayer(1L));
                assertEquals("Must roll dice before moving", exception.getMessage());
        }

        @Test
        void movePlayer_WhenWinsGame_ShouldFinishGame() {
                // Given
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
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(9), eq(9)))
                                .thenReturn(true);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response.getGameFinishedDto());
                assertTrue(response.getGameFinishedDto().getGameFinished());
                assertEquals(testUser.getId(), response.getGameFinishedDto().getWinnerUserId());
                assertEquals("player1", response.getGameFinishedDto().getWinnerUsername());
        }

        @Test
        void movePlayer_WhenLandingOnTeleportTile_ShouldTeleportPlayer() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(3);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(3), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(7); // Add teleport target
                        currentPlayer.setCurrentTilePosition(7);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.TELEPORT);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(3),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 7");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(7, currentPlayer.getCurrentTilePosition());
                assertEquals(7, response.getNewPosition());
                assertEquals(TileActionType.TELEPORT, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 7", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnDrawCardTile_ShouldDrawCardAndAdvanceTurn() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(0);

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(5), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                when(tileActionResolver.resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(5),
                                anyList()))
                                .thenReturn(new TileActionResolver.ActionResolutionResult(TileActionType.DRAW_CARD,
                                                "drink water"));
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), eq("drink water")))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 5 - Card: drink water");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(5, response.getNewPosition());
                assertEquals(TileActionType.DRAW_CARD, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 5 - Card: drink water", response.getMessage());
                // DRAW_CARD already advances turn in TileActionResolver, so GameplayServiceImpl should not call it again
                verify(turnAdvancer, never()).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnRollAgainTile_ShouldSetPhaseToRolling() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(4);
                currentPlayer.setCurrentTilePosition(0);
                GameTileEntity rollAgainTile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(4)
                                .actionType(TileActionType.ROLL_AGAIN)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(4), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        GameStateEntity gameState = invocation.getArgument(1);
                        gameState.setGamePhase(GamePhase.ROLLING);
                        gameState.setCurrentDiceRoll(null);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.ROLL_AGAIN);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(4),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 4");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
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
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(2);
                currentPlayer.setCurrentTilePosition(0);
                GameTileEntity moveForwardTile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(2)
                                .actionType(TileActionType.MOVE_FORWARD)
                                .actionValue(3)
                                .build();
                GameTileEntity targetTile = GameTileEntity.builder()
                                .id(2L)
                                .game(testGame)
                                .position(5)
                                .actionType(TileActionType.DEFAULT)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(2), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(5); // Add move forward target
                        currentPlayer.setCurrentTilePosition(5);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_FORWARD);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(2),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 5");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(5, currentPlayer.getCurrentTilePosition());
                assertEquals(5, response.getNewPosition());
                assertEquals(TileActionType.MOVE_FORWARD, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 5", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnMoveBackTile_ShouldMoveBack() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(0);
                GameTileEntity moveBackTile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(5)
                                .actionType(TileActionType.MOVE_BACK)
                                .actionValue(2)
                                .build();
                GameTileEntity targetTile = GameTileEntity.builder()
                                .id(2L)
                                .game(testGame)
                                .position(3)
                                .actionType(TileActionType.DEFAULT)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(5), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(3); // Add move back target
                currentPlayer.setCurrentTilePosition(3);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_BACK);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(5),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 3");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(3, currentPlayer.getCurrentTilePosition());
                assertEquals(3, response.getNewPosition());
                assertEquals(TileActionType.MOVE_BACK, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 3", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnMoveForwardTileWithNullActionValue_ShouldDefaultTo1() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(2);
                currentPlayer.setCurrentTilePosition(0);
                GameTileEntity moveForwardTile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(2)
                                .actionType(TileActionType.MOVE_FORWARD)
                                .actionValue(null) // Null action value
                                .build();
                GameTileEntity targetTile = GameTileEntity.builder()
                                .id(2L)
                                .game(testGame)
                                .position(3)
                                .actionType(TileActionType.DEFAULT)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(2), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(3); // Add move forward target (2 + 1 default)
                        currentPlayer.setCurrentTilePosition(3);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_FORWARD);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(2),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 3");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(3, currentPlayer.getCurrentTilePosition()); // 2 + 1 (default)
                assertEquals(3, response.getNewPosition());
                assertEquals(TileActionType.MOVE_FORWARD, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 2 > Moved to Tile 3", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnMoveBackTileWithNullActionValue_ShouldDefaultTo1() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(5);
                currentPlayer.setCurrentTilePosition(0);
                GameTileEntity moveBackTile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(5)
                                .actionType(TileActionType.MOVE_BACK)
                                .actionValue(null) // Null action value
                                .build();
                GameTileEntity targetTile = GameTileEntity.builder()
                                .id(2L)
                                .game(testGame)
                                .position(4)
                                .actionType(TileActionType.DEFAULT)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(5), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(4); // Add move back target (5 - 1 default)
                        currentPlayer.setCurrentTilePosition(4);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.MOVE_BACK);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(5),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 4");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(4, currentPlayer.getCurrentTilePosition()); // 5 - 1 (default)
                assertEquals(4, response.getNewPosition());
                assertEquals(TileActionType.MOVE_BACK, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 5 > Moved to Tile 4", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void movePlayer_WhenLandingOnTeleportTileWithNullActionValue_ShouldDefaultTo1() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.MOVING);
                testGameState.setCurrentDiceRoll(3);
                currentPlayer.setCurrentTilePosition(0);
                GameTileEntity teleportTile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(3)
                                .actionType(TileActionType.TELEPORT)
                                .actionValue(null) // Null action value
                                .build();
                GameTileEntity targetTile = GameTileEntity.builder()
                                .id(2L)
                                .game(testGame)
                                .position(1)
                                .actionType(TileActionType.DEFAULT)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(3), eq(9)))
                                .thenReturn(false);
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);
                doAnswer(invocation -> {
                        List<Integer> progression = invocation.getArgument(3);
                        progression.add(1); // Add teleport target (default to 1)
                        currentPlayer.setCurrentTilePosition(1);
                        return new TileActionResolver.ActionResolutionResult(TileActionType.TELEPORT);
                }).when(tileActionResolver).resolveAllActionsRecursively(eq(testSession), eq(testGameState), eq(3),
                                anyList());
                when(gameplayMessageBuilder.buildPositionProgressionMessage(anyList(), isNull()))
                                .thenReturn("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 1");

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(1, currentPlayer.getCurrentTilePosition()); // Default to 1
                assertEquals(1, response.getNewPosition());
                assertEquals(TileActionType.TELEPORT, response.getTileActionType());
                assertEquals("Moved to Tile 0 > Moved to Tile 3 > Moved to Tile 1", response.getMessage());
                verify(turnAdvancer).advanceTurn(testSession, testGameState);
        }

        @Test
        void getGameState_ShouldReturnGameState() {
                // Given
                when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.of(testGameState));

                // When
                GameStateDto result = gameplayService.getGameState(1L);

                // Then
                assertNotNull(result);
                assertEquals(1L, result.getSessionId());
                assertEquals(1L, result.getCurrentTurnPlayerId());
        }

        @Test
        void getGameState_WhenNotFound_ShouldThrowException() {
                // Given
                when(gameStateRepository.findBySession_Id(1L)).thenReturn(Optional.empty());

                // When & Then
                IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                () -> gameplayService.getGameState(1L));
                assertTrue(exception.getMessage().contains("Game state not found"));
        }
}
