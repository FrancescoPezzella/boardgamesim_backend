package com.bgs.board_game_api.business.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgs.board_game_api.business.game.util.WinConditionHandler;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WinConditionHandlerTest {

    @Mock
    private GameSessionRepository sessionRepository;

    @InjectMocks
    private WinConditionHandler winConditionHandler;

    private GameSessionEntity testSession;
    private GameSessionPlayerEntity testPlayer;
    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        testUser = UserEntity.builder()
                .id(1L)
                .username("player1")
                .email("player1@test.com")
                .build();

        testSession = GameSessionEntity.builder()
                .id(1L)
                .status(GameStatus.IN_PROGRESS)
                .build();

        testPlayer = GameSessionPlayerEntity.builder()
                .id(1L)
                .session(testSession)
                .user(testUser)
                .build();
    }

    @Test
    void checkAndHandleWinCondition_WhenPositionReachesLastTile_ShouldFinishGame() {
        // Arrange
        int position = 9;
        int lastTilePosition = 9;
        when(sessionRepository.save(any(GameSessionEntity.class))).thenReturn(testSession);

        // Act
        boolean result = winConditionHandler.checkAndHandleWinCondition(testSession, testPlayer, position,
                lastTilePosition);

        // Assert
        assertTrue(result);
        assertEquals(GameStatus.FINISHED, testSession.getStatus());
        assertEquals(testUser, testSession.getWinner());
        assertNotNull(testSession.getEndedAt());
        verify(sessionRepository).save(testSession);
    }

    @Test
    void checkAndHandleWinCondition_WhenPositionExceedsLastTile_ShouldFinishGame() {
        // Arrange
        int position = 10;
        int lastTilePosition = 9;
        when(sessionRepository.save(any(GameSessionEntity.class))).thenReturn(testSession);

        // Act
        boolean result = winConditionHandler.checkAndHandleWinCondition(testSession, testPlayer, position,
                lastTilePosition);

        // Assert
        assertTrue(result);
        assertEquals(GameStatus.FINISHED, testSession.getStatus());
        assertEquals(testUser, testSession.getWinner());
    }

}
