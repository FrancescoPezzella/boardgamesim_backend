package com.bgs.board_game_api.business;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.GameplayServiceImpl;
import com.bgs.board_game_api.business.game.util.CardDrawer;
import com.bgs.board_game_api.business.game.util.DiceRoller;
import com.bgs.board_game_api.business.game.util.GameBoardHelper;
import com.bgs.board_game_api.business.game.util.GameContext;
import com.bgs.board_game_api.business.game.util.GameStateValidator;
import com.bgs.board_game_api.business.game.util.TileActionHandler;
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
        private TileActionHandler tileActionHandler;
        @Mock
        private GameStateRepository gameStateRepository;
        @Mock
        private GameSessionPlayerRepository playerRepository;
        @Mock
        private GameTileRepository tileRepository;
        @Mock
        private CardDrawer cardDrawer;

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
                GameTileEntity tile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(3)
                                .actionType(TileActionType.DEFAULT)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.MOVING)).thenReturn(context);
                when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
                when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(3), eq(9)))
                                .thenReturn(false);
                when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(tile));
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);

                // When
                MovePlayerResponse response = gameplayService.movePlayer(1L);

                // Then
                assertNotNull(response);
                assertEquals(3, response.getNewPosition());
                assertEquals(3, currentPlayer.getCurrentTilePosition());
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
                when(tileRepository.findByGame_IdAndPosition(1L, 9)).thenReturn(Optional.empty());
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
        void resolveAction_WithTeleport_ShouldTeleportPlayer() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.ACTION_RESOLVING);
                currentPlayer.setCurrentTilePosition(3);
                GameTileEntity tile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(3)
                                .actionType(TileActionType.TELEPORT)
                                .actionValue(7)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ACTION_RESOLVING)).thenReturn(context);
                when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(tile));
                when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);

                // When
                ResolveActionResponse response = gameplayService.resolveAction(1L);

                // Then
                assertNotNull(response);
                assertEquals(7, currentPlayer.getCurrentTilePosition());
                assertNotNull(response.getGameFinishedDto());
                assertFalse(response.getGameFinishedDto().getGameFinished());
                verify(tileActionHandler).checkAndHandleTileAction(testSession, testGameState, 7);
        }

        @Test
        void resolveAction_WithDrawCard_ShouldDrawCard() {
                // Given
                GameContext context = new GameContext(testSession, testGameState);
                testGameState.setGamePhase(GamePhase.ACTION_RESOLVING);
                currentPlayer.setCurrentTilePosition(5);
                GameTileEntity tile = GameTileEntity.builder()
                                .id(1L)
                                .game(testGame)
                                .position(5)
                                .actionType(TileActionType.DRAW_CARD)
                                .build();

                when(gameStateValidator.validateAndLoadGameContext(1L, GamePhase.ACTION_RESOLVING)).thenReturn(context);
                when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(tile));
                when(cardDrawer.drawRandomCard(testSession, testGame.getDeck())).thenReturn("drink water");
                when(gameStateRepository.save(any(GameStateEntity.class))).thenReturn(testGameState);

                // When
                ResolveActionResponse response = gameplayService.resolveAction(1L);

                // Then
                assertNotNull(response);
                assertEquals("drink water", response.getActionResult());
                assertNotNull(response.getGameFinishedDto());
                assertFalse(response.getGameFinishedDto().getGameFinished());
                verify(cardDrawer).drawRandomCard(testSession, testGame.getDeck());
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
