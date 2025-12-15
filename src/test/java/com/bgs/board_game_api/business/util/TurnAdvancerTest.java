package com.bgs.board_game_api.business.util;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.TurnAdvancer;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.persistence.GameSessionPlayerRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TurnAdvancerTest {

    @Mock
    private GameSessionPlayerRepository playerRepository;

    @InjectMocks
    private TurnAdvancer turnAdvancer;

    private GameSessionEntity testSession;
    private GameStateEntity testGameState;
    private GameSessionPlayerEntity player1;
    private GameSessionPlayerEntity player2;
    private GameSessionPlayerEntity player3;
    private List<GameSessionPlayerEntity> allPlayers;

    @BeforeEach
    void setUp() {
        UserEntity user1 = UserEntity.builder()
                .id(1L)
                .username("player1")
                .email("p1@test.com")
                .build();
        UserEntity user2 = UserEntity.builder()
                .id(2L)
                .username("player2")
                .email("p2@test.com")
                .build();
        UserEntity user3 = UserEntity.builder()
                .id(3L)
                .username("player3")
                .email("p3@test.com")
                .build();

        testSession = GameSessionEntity.builder()
                .id(1L)
                .build();

        player1 = GameSessionPlayerEntity.builder()
                .id(1L)
                .session(testSession)
                .user(user1)
                .playerOrder(1)
                .build();

        player2 = GameSessionPlayerEntity.builder()
                .id(2L)
                .session(testSession)
                .user(user2)
                .playerOrder(2)
                .build();

        player3 = GameSessionPlayerEntity.builder()
                .id(3L)
                .session(testSession)
                .user(user3)
                .playerOrder(3)
                .build();

        allPlayers = Arrays.asList(player1, player2, player3);

        testGameState = GameStateEntity.builder()
                .id(1L)
                .session(testSession)
                .currentTurnPlayer(player1)
                .currentTurnNumber(1)
                .gamePhase(GamePhase.MOVING)
                .currentDiceRoll(3)
                .pendingActionValue(5)
                .build();
    }

    @Test
    void advanceTurn_ShouldMoveToNextPlayer() {
        // Arrange
        when(playerRepository.findBySession_IdOrderByPlayerOrderAsc(1L)).thenReturn(allPlayers);

        // Act
        turnAdvancer.advanceTurn(testSession, testGameState);

        // Assert
        assertEquals(player2.getId(), testGameState.getCurrentTurnPlayer().getId());
        assertEquals(2, testGameState.getCurrentTurnNumber());
        assertEquals(GamePhase.ROLLING, testGameState.getGamePhase());
        assertNull(testGameState.getCurrentDiceRoll());
        assertNull(testGameState.getPendingActionValue());
    }

    @Test
    void advanceTurn_WhenLastPlayer_ShouldWrapToFirstPlayer() {
        // Arrange
        testGameState.setCurrentTurnPlayer(player3);
        testGameState.setCurrentTurnNumber(3);
        when(playerRepository.findBySession_IdOrderByPlayerOrderAsc(1L)).thenReturn(allPlayers);

        // Act
        turnAdvancer.advanceTurn(testSession, testGameState);

        // Assert
        assertEquals(player1.getId(), testGameState.getCurrentTurnPlayer().getId());
        assertEquals(4, testGameState.getCurrentTurnNumber());
    }

    @Test
    void advanceTurn_WithNoPlayers_ShouldThrowException() {
        // Arrange
        when(playerRepository.findBySession_IdOrderByPlayerOrderAsc(1L)).thenReturn(List.of());

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> turnAdvancer.advanceTurn(testSession, testGameState));
        assertEquals("No players in session", exception.getMessage());
    }

}
