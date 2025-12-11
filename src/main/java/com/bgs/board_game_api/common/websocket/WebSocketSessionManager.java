package com.bgs.board_game_api.common.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class WebSocketSessionManager {

    // Map: sessionId -> Set of WebSocket sessions connected to that game session
    private final Map<Long, Map<String, WebSocketSession>> sessionConnections = new ConcurrentHashMap<>();

    public void addSession(Long gameSessionId, WebSocketSession webSocketSession) {
        sessionConnections.computeIfAbsent(gameSessionId, k -> new ConcurrentHashMap<>())
                .put(webSocketSession.getId(), webSocketSession);
        log.debug("Added WebSocket session {} to game session {}", webSocketSession.getId(), gameSessionId);
    }

    public void removeSession(Long gameSessionId, WebSocketSession webSocketSession) {
        Map<String, WebSocketSession> connections = sessionConnections.get(gameSessionId);
        if (connections != null) {
            connections.remove(webSocketSession.getId());
            if (connections.isEmpty()) {
                sessionConnections.remove(gameSessionId);
            }
            log.debug("Removed WebSocket session {} from game session {}", webSocketSession.getId(), gameSessionId);
        }
    }

    public void broadcastToSession(Long gameSessionId, String message) {
        Map<String, WebSocketSession> connections = sessionConnections.get(gameSessionId);
        if (connections == null || connections.isEmpty()) {
            log.debug("No WebSocket connections found for game session {}", gameSessionId);
            return;
        }

        TextMessage textMessage = new TextMessage(message);
        int sentCount = 0;
        int failedCount = 0;

        for (WebSocketSession session : connections.values()) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                    sentCount++;
                } else {
                    // Remove closed sessions
                    connections.remove(session.getId());
                    failedCount++;
                }
            } catch (IOException e) {
                log.error("Failed to send WebSocket message to session {}: {}", session.getId(), e.getMessage());
                connections.remove(session.getId());
                failedCount++;
            }
        }

        log.info("Broadcasted message to game session {}: {} sent, {} failed", gameSessionId, sentCount, failedCount);
    }
}
