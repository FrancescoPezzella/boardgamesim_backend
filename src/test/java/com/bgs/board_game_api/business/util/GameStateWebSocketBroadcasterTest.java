package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.business.game.util.GameStateWebSocketBroadcaster;
import com.bgs.board_game_api.common.enums.GamePhase;
import com.bgs.board_game_api.common.websocket.WebSocketSessionManager;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionPlayerEntity;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameStateWebSocketBroadcasterTest {

    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private WebSocketSessionManager webSocketSessionManager;

    @InjectMocks
    private GameStateWebSocketBroadcaster broadcaster;

    private GameStateEntity testGameState;

    @BeforeEach
    void setUp() {
        UserEntity testUser = UserEntity.builder()
                .id(1L)
                .username("player1")
                .email("player1@test.com")
                .build();

        GameSessionEntity testSession = GameSessionEntity.builder()
                .id(1L)
                .sessionName("Test Session")
                .build();

        GameSessionPlayerEntity testPlayer = GameSessionPlayerEntity.builder()
                .id(1L)
                .session(testSession)
                .user(testUser)
                .build();

        testGameState = GameStateEntity.builder()
                .id(1L)
                .session(testSession)
                .currentTurnPlayer(testPlayer)
                .currentTurnNumber(1)
                .gamePhase(GamePhase.ROLLING)
                .build();
    }

    @Test
    void broadcastGameStateUpdate_ShouldBroadcastSuccessfully() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        String message = "Dice rolled: 4";
        String jsonMessage = "{\"type\":\"GAME_STATE_UPDATE\",\"data\":{},\"message\":\"Dice rolled: 4\"}";

        when(objectMapper.writeValueAsString(any())).thenReturn(jsonMessage);
        doNothing().when(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);

        // Act
        broadcaster.broadcastGameStateUpdate(sessionId, testGameState, message);

        // Assert
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);
    }

    @Test
    void broadcastGameStateUpdate_WithNullMessage_ShouldBroadcastSuccessfully() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        String message = null;
        String jsonMessage = "{\"type\":\"GAME_STATE_UPDATE\",\"data\":{},\"message\":null}";

        when(objectMapper.writeValueAsString(any())).thenReturn(jsonMessage);
        doNothing().when(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);

        // Act
        broadcaster.broadcastGameStateUpdate(sessionId, testGameState, message);

        // Assert
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);
    }

    @Test
    void broadcastGameStateUpdate_WhenJsonProcessingFails_ShouldLogAndNotThrow() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        String message = "Test message";
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("JSON error") {});

        // Act & Assert
        assertDoesNotThrow(() -> broadcaster.broadcastGameStateUpdate(sessionId, testGameState, message));
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager, never()).broadcastToSession(anyLong(), anyString());
    }

    @Test
    void broadcastGameStateUpdate_WhenBroadcastFails_ShouldLogAndNotThrow() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        String message = "Test message";
        String jsonMessage = "{\"type\":\"GAME_STATE_UPDATE\",\"data\":{},\"message\":\"Test message\"}";

        when(objectMapper.writeValueAsString(any())).thenReturn(jsonMessage);
        doThrow(new RuntimeException("Broadcast failed")).when(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);

        // Act & Assert
        assertDoesNotThrow(() -> broadcaster.broadcastGameStateUpdate(sessionId, testGameState, message));
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);
    }
}
