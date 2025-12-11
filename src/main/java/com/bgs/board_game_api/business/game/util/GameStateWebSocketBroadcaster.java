package com.bgs.board_game_api.business.game.util;

import com.bgs.board_game_api.common.websocket.WebSocketSessionManager;
import com.bgs.board_game_api.dto.gameplay.GameStateDto;
import com.bgs.board_game_api.mapper.GameStateMapper;
import com.bgs.board_game_api.persistence.entity.GameStateEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@AllArgsConstructor
public class GameStateWebSocketBroadcaster {

    private static final String GAME_STATE_UPDATE_MESSAGE_TYPE = "GAME_STATE_UPDATE";

    private final ObjectMapper objectMapper;
    private final WebSocketSessionManager webSocketSessionManager;

    public void broadcastGameStateUpdate(long sessionId, GameStateEntity gameState, String message) {
        try {
            GameStateDto gameStateDto = GameStateMapper.toDto(gameState);
            Map<String, Object> wsMessage = new HashMap<>();
            wsMessage.put("type", GAME_STATE_UPDATE_MESSAGE_TYPE);
            wsMessage.put("data", gameStateDto);
            wsMessage.put("message", message);
            String jsonMessage = objectMapper.writeValueAsString(wsMessage);
            webSocketSessionManager.broadcastToSession(sessionId, jsonMessage);
        } catch (Exception e) {
            log.warn("Failed to broadcast game state update for session {}: {}", sessionId, e.getMessage());
        }
    }
}
