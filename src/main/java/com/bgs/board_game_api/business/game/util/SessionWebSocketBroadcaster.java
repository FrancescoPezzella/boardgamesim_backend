package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.exception.SessionNotFoundException;
import com.bgs.board_game_api.common.websocket.WebSocketSessionManager;
import com.bgs.board_game_api.dto.session.SessionDto;
import com.bgs.board_game_api.mapper.GameSessionMapper;
import com.bgs.board_game_api.persistence.GameSessionRepository;
import com.bgs.board_game_api.persistence.entity.GameSessionEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@AllArgsConstructor
public class SessionWebSocketBroadcaster {

    private static final String SESSION_UPDATE_MESSAGE_TYPE = "SESSION_UPDATE";

    private final GameSessionRepository sessionRepository;
    private final ObjectMapper objectMapper;
    private final WebSocketSessionManager webSocketSessionManager;

    public void broadcastSessionUpdate(long sessionId) {
        try {
            // Reload session to get updated data
            GameSessionEntity updatedSession = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new SessionNotFoundException(sessionId));
            SessionDto sessionDto = GameSessionMapper.toDto(updatedSession);

            Map<String, Object> message = new HashMap<>();
            message.put("type", SESSION_UPDATE_MESSAGE_TYPE);
            message.put("data", sessionDto);
            String jsonMessage = objectMapper.writeValueAsString(message);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            // Log error but don't fail the operation
            // WebSocket broadcast is best-effort
            log.warn("Failed to broadcast session update for session {}: {}", sessionId, e.getMessage());
        }
    }
}
