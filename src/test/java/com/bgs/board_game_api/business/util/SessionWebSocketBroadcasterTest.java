package com.bgs.board_game_api.business.util;

import com.bgs.board_game_api.business.game.util.SessionWebSocketBroadcaster;
import com.bgs.board_game_api.common.enums.GameStatus;
import com.bgs.board_game_api.common.enums.WinConditionType;
import com.bgs.board_game_api.common.websocket.WebSocketSessionManager;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.entity.GameEntity;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.bgs.board_game_api.persistence.entity.UserEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionWebSocketBroadcasterTest {

    @Mock
    private GameSessionRepository sessionRepository;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private WebSocketSessionManager webSocketSessionManager;

    @InjectMocks
    private SessionWebSocketBroadcaster broadcaster;

    private GameSessionEntity testSession;

    @BeforeEach
    void setUp() {
        UserEntity testHost = UserEntity.builder()
                .id(1L)
                .username("host")
                .email("host@test.com")
                .password("password")
                .build();

        GameEntity testGame = GameEntity.builder()
                .id(1L)
                .gameName("Test Game")
                .description("Test Description")
                .creator(testHost)
                .winConditionType(WinConditionType.REACH_END)
                .createdAt(LocalDateTime.now())
                .tiles(new ArrayList<>())
                .build();

        testSession = GameSessionEntity.builder()
                .id(1L)
                .game(testGame)
                .host(testHost)
                .sessionName("Test Session")
                .status(GameStatus.NOT_STARTED)
                .minPlayers(2)
                .maxPlayers(4)
                .createdAt(LocalDateTime.now())
                .players(new ArrayList<>())
                .build();
    }

    @Test
    void broadcastSessionUpdate_ShouldBroadcastSuccessfully() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        String jsonMessage = "{\"type\":\"SESSION_UPDATE\",\"data\":{}}";

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(objectMapper.writeValueAsString(any())).thenReturn(jsonMessage);
        doNothing().when(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);

        // Act
        broadcaster.broadcastSessionUpdate(sessionId);

        // Assert
        verify(sessionRepository).findById(sessionId);
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);
    }

    @Test
    void broadcastSessionUpdate_WhenSessionNotFound_ShouldLogAndNotThrow() {
        // Arrange
        long sessionId = 999L;
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // Act & Assert
        assertDoesNotThrow(() -> broadcaster.broadcastSessionUpdate(sessionId));
        verify(sessionRepository).findById(sessionId);
        verify(webSocketSessionManager, never()).broadcastToSession(anyLong(), anyString());
    }

    @Test
    void broadcastSessionUpdate_WhenJsonProcessingFails_ShouldLogAndNotThrow() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("JSON error") {});

        // Act & Assert
        assertDoesNotThrow(() -> broadcaster.broadcastSessionUpdate(sessionId));
        verify(sessionRepository).findById(sessionId);
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager, never()).broadcastToSession(anyLong(), anyString());
    }

    @Test
    void broadcastSessionUpdate_WhenBroadcastFails_ShouldLogAndNotThrow() throws JsonProcessingException {
        // Arrange
        long sessionId = 1L;
        String jsonMessage = "{\"type\":\"SESSION_UPDATE\",\"data\":{}}";

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(testSession));
        when(objectMapper.writeValueAsString(any())).thenReturn(jsonMessage);
        doThrow(new RuntimeException("Broadcast failed")).when(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);

        // Act & Assert
        assertDoesNotThrow(() -> broadcaster.broadcastSessionUpdate(sessionId));
        verify(sessionRepository).findById(sessionId);
        verify(objectMapper).writeValueAsString(any());
        verify(webSocketSessionManager).broadcastToSession(sessionId, jsonMessage);
    }
}
