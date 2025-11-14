package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.business.game.util.*;
import com.bgs.board_game_api.common.enums.DeckType;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TileActionResolverTest {

    @Mock
    private GameTileRepository tileRepository;
    @Mock
    private GameSessionPlayerRepository playerRepository;
    @Mock
    private GameBoardHelper gameBoardHelper;
    @Mock
    private WinConditionHandler winConditionHandler;
    @Mock
    private CardDrawer cardDrawer;
    @Mock
    private TurnAdvancer turnAdvancer;

    @InjectMocks
    private TileActionResolver tileActionResolver;

    private GameSessionEntity testSession;
    private GameStateEntity testGameState;
    private GameSessionPlayerEntity currentPlayer;
    private GameEntity testGame;
    private DeckEntity testDeck;

    @BeforeEach
    void setUp() {
        UserEntity testUser = UserEntity.builder()
                .id(1L)
                .username("player1")
                .email("player1@test.com")
                .build();

        testDeck = DeckEntity.builder()
                .id(1L)
                .deckType(DeckType.CUSTOM_DECK)
                .displayName("Custom Deck")
                .build();

        testGame = GameEntity.builder()
                .id(1L)
                .gameName("Test Game")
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
                .gamePhase(GamePhase.MOVING)
                .build();
    }

    @Test
    void resolveAllActionsRecursively_WhenGameFinished_ShouldReturnNullAction() {
        // Given
        testSession.setStatus(GameStatus.FINISHED);
        List<Integer> positionProgression = new ArrayList<>();

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 5, positionProgression);

        // Then
        assertNotNull(result);
        assertNull(result.actionType());
        assertNull(result.cardMessage());
        verify(tileRepository, never()).findByGame_IdAndPosition(any(), anyInt());
    }

    @Test
    void resolveAllActionsRecursively_WhenNoTileFound_ShouldReturnDefault() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.empty());

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 5, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.DEFAULT, result.actionType());
        assertNull(result.cardMessage());
        verify(tileRepository).findByGame_IdAndPosition(1L, 5);
    }

    @Test
    void resolveAllActionsRecursively_WhenDefaultAction_ShouldReturnDefault() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        GameTileEntity tile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(5)
                .actionType(TileActionType.DEFAULT)
                .build();
        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(tile));

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 5, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.DEFAULT, result.actionType());
        assertNull(result.cardMessage());
        verify(tileRepository).findByGame_IdAndPosition(1L, 5);
    }

    @Test
    void resolveAllActionsRecursively_WhenTeleportAction_ShouldTeleportAndResolveRecursively() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        GameTileEntity teleportTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(3)
                .actionType(TileActionType.TELEPORT)
                .actionValue(7)
                .build();
        GameTileEntity targetTile = GameTileEntity.builder()
                .id(2L)
                .game(testGame)
                .position(7)
                .actionType(TileActionType.DEFAULT)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(teleportTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 7)).thenReturn(Optional.of(targetTile));
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 3, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.TELEPORT, result.actionType());
        assertEquals(7, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(7));
        verify(playerRepository).save(currentPlayer);
        verify(tileRepository).findByGame_IdAndPosition(1L, 3);
        verify(tileRepository).findByGame_IdAndPosition(1L, 7);
    }

    @Test
    void resolveAllActionsRecursively_WhenTeleportActionWithNullValue_ShouldDefaultTo1() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        GameTileEntity teleportTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(3)
                .actionType(TileActionType.TELEPORT)
                .actionValue(null)
                .build();
        GameTileEntity targetTile = GameTileEntity.builder()
                .id(2L)
                .game(testGame)
                .position(1)
                .actionType(TileActionType.DEFAULT)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(teleportTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 1)).thenReturn(Optional.of(targetTile));
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 3, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.TELEPORT, result.actionType());
        assertEquals(1, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(1));
        verify(playerRepository).save(currentPlayer);
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveForwardAction_ShouldMoveForwardAndResolveRecursively() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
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

        when(tileRepository.findByGame_IdAndPosition(1L, 2)).thenReturn(Optional.of(moveForwardTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(targetTile));
        when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
        when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(5), eq(9)))
                .thenReturn(false);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 2, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_FORWARD, result.actionType());
        assertEquals(5, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(5));
        verify(playerRepository).save(currentPlayer);
        verify(winConditionHandler).checkAndHandleWinCondition(testSession, currentPlayer, 5, 9);
        verify(tileRepository).findByGame_IdAndPosition(1L, 2);
        verify(tileRepository).findByGame_IdAndPosition(1L, 5);
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveForwardActionWithNullValue_ShouldDefaultTo1() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        GameTileEntity moveForwardTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(2)
                .actionType(TileActionType.MOVE_FORWARD)
                .actionValue(null)
                .build();
        GameTileEntity targetTile = GameTileEntity.builder()
                .id(2L)
                .game(testGame)
                .position(3)
                .actionType(TileActionType.DEFAULT)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 2)).thenReturn(Optional.of(moveForwardTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(targetTile));
        when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
        when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(3), eq(9)))
                .thenReturn(false);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 2, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_FORWARD, result.actionType());
        assertEquals(3, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(3));
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveForwardExceedsLastTile_ShouldCapAtLastTile() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        GameTileEntity moveForwardTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(8)
                .actionType(TileActionType.MOVE_FORWARD)
                .actionValue(5)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 8)).thenReturn(Optional.of(moveForwardTile));
        when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
        when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(9), eq(9)))
                .thenReturn(false);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 8, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_FORWARD, result.actionType());
        assertEquals(9, currentPlayer.getCurrentTilePosition()); // Capped at 9
        assertTrue(positionProgression.contains(9));
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveForwardWinsGame_ShouldNotResolveRecursively() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        GameTileEntity moveForwardTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(8)
                .actionType(TileActionType.MOVE_FORWARD)
                .actionValue(1)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 8)).thenReturn(Optional.of(moveForwardTile));
        when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
        when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(9), eq(9)))
                .thenReturn(true);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 8, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_FORWARD, result.actionType());
        assertEquals(9, currentPlayer.getCurrentTilePosition());
        // Should not call findByGame_IdAndPosition for position 9 since game finished
        verify(tileRepository, never()).findByGame_IdAndPosition(1L, 9);
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveBackAction_ShouldMoveBackAndResolveRecursively() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        currentPlayer.setCurrentTilePosition(5);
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

        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(moveBackTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(targetTile));
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 5, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_BACK, result.actionType());
        assertEquals(3, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(3));
        verify(playerRepository).save(currentPlayer);
        verify(tileRepository).findByGame_IdAndPosition(1L, 5);
        verify(tileRepository).findByGame_IdAndPosition(1L, 3);
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveBackActionWithNullValue_ShouldDefaultTo1() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        currentPlayer.setCurrentTilePosition(5);
        GameTileEntity moveBackTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(5)
                .actionType(TileActionType.MOVE_BACK)
                .actionValue(null)
                .build();
        GameTileEntity targetTile = GameTileEntity.builder()
                .id(2L)
                .game(testGame)
                .position(4)
                .actionType(TileActionType.DEFAULT)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(moveBackTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 4)).thenReturn(Optional.of(targetTile));
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 5, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_BACK, result.actionType());
        assertEquals(4, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(4));
    }

    @Test
    void resolveAllActionsRecursively_WhenMoveBackBelowZero_ShouldCapAtZero() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        currentPlayer.setCurrentTilePosition(1);
        GameTileEntity moveBackTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(1)
                .actionType(TileActionType.MOVE_BACK)
                .actionValue(5)
                .build();
        GameTileEntity targetTile = GameTileEntity.builder()
                .id(2L)
                .game(testGame)
                .position(0)
                .actionType(TileActionType.DEFAULT)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 1)).thenReturn(Optional.of(moveBackTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 0)).thenReturn(Optional.of(targetTile));
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 1, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.MOVE_BACK, result.actionType());
        assertEquals(0, currentPlayer.getCurrentTilePosition()); // Capped at 0
        assertTrue(positionProgression.contains(0));
    }

    @Test
    void resolveAllActionsRecursively_WhenRollAgainAction_ShouldSetPhaseToRolling() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        testGameState.setGamePhase(GamePhase.MOVING);
        testGameState.setCurrentDiceRoll(4);
        GameTileEntity rollAgainTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(4)
                .actionType(TileActionType.ROLL_AGAIN)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 4)).thenReturn(Optional.of(rollAgainTile));

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 4, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.ROLL_AGAIN, result.actionType());
        assertEquals(GamePhase.ROLLING, testGameState.getGamePhase());
        assertNull(testGameState.getCurrentDiceRoll());
        verify(tileRepository).findByGame_IdAndPosition(1L, 4);
    }

    @Test
    void resolveAllActionsRecursively_WhenDrawCardAction_ShouldDrawCardAndAdvanceTurn() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        String cardText = "drink water";
        GameTileEntity drawCardTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(5)
                .actionType(TileActionType.DRAW_CARD)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(drawCardTile));
        when(cardDrawer.drawRandomCard(testSession, testDeck)).thenReturn(cardText);
        doNothing().when(turnAdvancer).advanceTurn(testSession, testGameState);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 5, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.DRAW_CARD, result.actionType());
        assertEquals(cardText, result.cardMessage());
        verify(cardDrawer).drawRandomCard(testSession, testDeck);
        verify(turnAdvancer).advanceTurn(testSession, testGameState);
        verify(tileRepository).findByGame_IdAndPosition(1L, 5);
    }

    @Test
    void resolveAllActionsRecursively_WhenChainedActions_ShouldResolveAllRecursively() {
        // Given
        List<Integer> positionProgression = new ArrayList<>();
        // Teleport from 3 to 7, then move forward from 7 to 9
        GameTileEntity teleportTile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(3)
                .actionType(TileActionType.TELEPORT)
                .actionValue(7)
                .build();
        GameTileEntity moveForwardTile = GameTileEntity.builder()
                .id(2L)
                .game(testGame)
                .position(7)
                .actionType(TileActionType.MOVE_FORWARD)
                .actionValue(2)
                .build();
        GameTileEntity finalTile = GameTileEntity.builder()
                .id(3L)
                .game(testGame)
                .position(9)
                .actionType(TileActionType.DEFAULT)
                .build();

        when(tileRepository.findByGame_IdAndPosition(1L, 3)).thenReturn(Optional.of(teleportTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 7)).thenReturn(Optional.of(moveForwardTile));
        when(tileRepository.findByGame_IdAndPosition(1L, 9)).thenReturn(Optional.of(finalTile));
        when(gameBoardHelper.getLastTilePosition(1L)).thenReturn(9);
        when(winConditionHandler.checkAndHandleWinCondition(eq(testSession), eq(currentPlayer), eq(9), eq(9)))
                .thenReturn(false);
        when(playerRepository.save(any(GameSessionPlayerEntity.class))).thenReturn(currentPlayer);

        // When
        TileActionResolver.ActionResolutionResult result = tileActionResolver.resolveAllActionsRecursively(
                testSession, testGameState, 3, positionProgression);

        // Then
        assertNotNull(result);
        assertEquals(TileActionType.TELEPORT, result.actionType());
        assertEquals(9, currentPlayer.getCurrentTilePosition());
        assertTrue(positionProgression.contains(7));
        assertTrue(positionProgression.contains(9));
        verify(tileRepository).findByGame_IdAndPosition(1L, 3);
        verify(tileRepository).findByGame_IdAndPosition(1L, 7);
        verify(tileRepository).findByGame_IdAndPosition(1L, 9);
    }
}
