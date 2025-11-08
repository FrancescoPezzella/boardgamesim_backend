package com.bgs.board_game_api.business.util;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.TileActionHandler;
import com.bgs.board_game_api.business.game.util.TurnAdvancer;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.TileActionType;
import com.bgs.board_game_api.persistence.GameTileRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.GameTileEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TileActionHandlerTest {

    @Mock
    private GameTileRepository tileRepository;
    @Mock
    private TurnAdvancer turnAdvancer;

    @InjectMocks
    private TileActionHandler tileActionHandler;

    private GameSessionEntity testSession;
    private GameStateEntity testGameState;
    private GameEntity testGame;

    @BeforeEach
    void setUp() {
        testGame = GameEntity.builder()
                .id(1L)
                .gameName("Test Game")
                .build();

        testSession = GameSessionEntity.builder()
                .id(1L)
                .game(testGame)
                .status(GameStatus.IN_PROGRESS)
                .build();

        GameSessionPlayerEntity testPlayer = GameSessionPlayerEntity.builder()
                .id(1L)
                .session(testSession)
                .currentTilePosition(5)
                .build();

        testGameState = GameStateEntity.builder()
                .id(1L)
                .session(testSession)
                .currentTurnPlayer(testPlayer)
                .gamePhase(GamePhase.ACTION_RESOLVING)
                .build();
    }

    @Test
    void checkAndHandleTileAction_WithActionTile_ShouldSetPhaseToActionResolving() {
        // Given
        GameTileEntity tile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(5)
                .actionType(TileActionType.TELEPORT)
                .actionValue(3)
                .build();
        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(tile));

        // When
        tileActionHandler.checkAndHandleTileAction(testSession, testGameState, 5);

        // Then
        assertEquals(GamePhase.ACTION_RESOLVING, testGameState.getGamePhase());
        assertEquals(3, testGameState.getPendingActionValue());
        verify(turnAdvancer, never()).advanceTurn(any(), any());
    }

    @Test
    void checkAndHandleTileAction_WithDefaultTile_ShouldAdvanceTurn() {
        // Given
        GameTileEntity tile = GameTileEntity.builder()
                .id(1L)
                .game(testGame)
                .position(5)
                .actionType(TileActionType.DEFAULT)
                .build();
        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.of(tile));

        // When
        tileActionHandler.checkAndHandleTileAction(testSession, testGameState, 5);

        // Then
        verify(turnAdvancer).advanceTurn(testSession, testGameState);
    }

    @Test
    void checkAndHandleTileAction_WhenTileNotFound_ShouldAdvanceTurn() {
        // Given
        when(tileRepository.findByGame_IdAndPosition(1L, 5)).thenReturn(Optional.empty());

        // When
        tileActionHandler.checkAndHandleTileAction(testSession, testGameState, 5);

        // Then
        verify(turnAdvancer).advanceTurn(testSession, testGameState);
    }

}
