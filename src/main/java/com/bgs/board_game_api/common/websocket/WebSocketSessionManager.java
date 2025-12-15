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
        if (gameSessionId == null) {
            log.warn("Attempted to add WebSocket session with null game session ID. WebSocket Session: {}", 
                    webSocketSession.getId());
            return;
        }
        
        if (webSocketSession == null || !webSocketSession.isOpen()) {
            log.warn("Attempted to add null or closed WebSocket session for game session {}", gameSessionId);
            return;
        }
        
        try {
            sessionConnections.computeIfAbsent(gameSessionId, k -> new ConcurrentHashMap<>())
                    .put(webSocketSession.getId(), webSocketSession);
            log.debug("Added WebSocket session {} to game session {}", webSocketSession.getId(), gameSessionId);
        } catch (Exception e) {
            log.error("Error adding WebSocket session {} to game session {}: {}", 
                    webSocketSession.getId(), gameSessionId, e.getMessage(), e);
        }
    }

    public void removeSession(Long gameSessionId, WebSocketSession webSocketSession) {
        if (gameSessionId == null) {
            log.warn("Attempted to remove WebSocket session with null game session ID. WebSocket Session: {}", 
                    webSocketSession != null ? webSocketSession.getId() : "null");
            return;
        }
        
        if (webSocketSession == null) {
            log.warn("Attempted to remove null WebSocket session for game session {}", gameSessionId);
            return;
        }
        
        try {
            Map<String, WebSocketSession> connections = sessionConnections.get(gameSessionId);
            if (connections != null) {
                WebSocketSession removed = connections.remove(webSocketSession.getId());
                if (removed != null) {
                    log.debug("Removed WebSocket session {} from game session {}", webSocketSession.getId(), gameSessionId);
                } else {
                    log.debug("WebSocket session {} not found in game session {} connections", 
                            webSocketSession.getId(), gameSessionId);
                }
                
                if (connections.isEmpty()) {
                    sessionConnections.remove(gameSessionId);
                    log.debug("Removed empty game session {} from connections map", gameSessionId);
                }
            } else {
                log.debug("No connections found for game session {} when attempting to remove session {}", 
                        gameSessionId, webSocketSession.getId());
            }
        } catch (Exception e) {
            log.error("Error removing WebSocket session {} from game session {}: {}", 
                    webSocketSession.getId(), gameSessionId, e.getMessage(), e);
        }
    }

    public void broadcastToSession(Long gameSessionId, String message) {
        if (!isValidBroadcastParameters(gameSessionId, message)) {
            return;
        }
        
        Map<String, WebSocketSession> connections = getConnectionsForSession(gameSessionId);
        if (connections.isEmpty()) {
            return;
        }

        TextMessage textMessage = createTextMessage(message, gameSessionId);
        if (textMessage == null) {
            return;
        }

        BroadcastResult result = broadcastToSessions(connections, textMessage, gameSessionId, null);
        cleanupEmptyConnections(gameSessionId, connections);
        
        log.info("Broadcasted message to game session {}: {} sent, {} closed, {} failed", 
                gameSessionId, result.sentCount, result.closedCount, result.failedCount);
    }

    public void broadcastToSessionExcluding(Long gameSessionId, String message, String excludeSessionId) {
        if (!isValidBroadcastParameters(gameSessionId, message)) {
            return;
        }
        
        Map<String, WebSocketSession> connections = getConnectionsForSession(gameSessionId);
        if (connections.isEmpty()) {
            return;
        }

        TextMessage textMessage = createTextMessage(message, gameSessionId);
        if (textMessage == null) {
            return;
        }

        BroadcastResult result = broadcastToSessions(connections, textMessage, gameSessionId, excludeSessionId);
        cleanupEmptyConnections(gameSessionId, connections);
        
        log.debug("Broadcasted message to game session {} (excluding {}): {} sent, {} excluded, {} closed, {} failed", 
                gameSessionId, excludeSessionId, result.sentCount, result.excludedCount, result.closedCount, result.failedCount);
    }

    private boolean isValidBroadcastParameters(Long gameSessionId, String message) {
        if (gameSessionId == null) {
            log.warn("Attempted to broadcast to null game session ID");
            return false;
        }
        
        if (message == null || message.isEmpty()) {
            log.warn("Attempted to broadcast null or empty message to game session {}", gameSessionId);
            return false;
        }
        
        return true;
    }

    private Map<String, WebSocketSession> getConnectionsForSession(Long gameSessionId) {
        Map<String, WebSocketSession> connections = sessionConnections.get(gameSessionId);
        if (connections == null || connections.isEmpty()) {
            log.debug("No WebSocket connections found for game session {}", gameSessionId);
            return new ConcurrentHashMap<>();
        }
        return connections;
    }

    private TextMessage createTextMessage(String message, Long gameSessionId) {
        try {
            return new TextMessage(message);
        } catch (Exception e) {
            log.error("Failed to create TextMessage for game session {}: {}", gameSessionId, e.getMessage(), e);
            return null;
        }
    }

    private BroadcastResult broadcastToSessions(Map<String, WebSocketSession> connections, 
                                                 TextMessage textMessage, 
                                                 Long gameSessionId, 
                                                 String excludeSessionId) {
        BroadcastResult result = new BroadcastResult();
        var sessionsToProcess = connections.values().toArray(new WebSocketSession[0]);
        
        for (WebSocketSession session : sessionsToProcess) {
            if (shouldSkipSession(session, gameSessionId, excludeSessionId, result)) {
                continue;
            }
            
            SessionSendResult sendResult = sendMessageToSession(session, textMessage, gameSessionId, connections);
            result.sentCount += sendResult.sentCount;
            result.failedCount += sendResult.failedCount;
            result.closedCount += sendResult.closedCount;
        }
        
        return result;
    }

    private boolean shouldSkipSession(WebSocketSession session, Long gameSessionId, 
                                     String excludeSessionId, BroadcastResult result) {
        if (session == null) {
            log.warn("Found null session in connections for game session {}", gameSessionId);
            result.failedCount++;
            return true;
        }
        
        if (excludeSessionId != null && session.getId().equals(excludeSessionId)) {
            result.excludedCount++;
            return true;
        }
        
        return false;
    }

    private SessionSendResult sendMessageToSession(WebSocketSession session, 
                                                    TextMessage textMessage, 
                                                    Long gameSessionId,
                                                    Map<String, WebSocketSession> connections) {
        SessionSendResult result = new SessionSendResult();
        
        try {
            if (session.isOpen()) {
                session.sendMessage(textMessage);
                result.sentCount = 1;
            } else {
                removeSessionFromConnections(connections, session.getId());
                result.closedCount = 1;
                log.debug("Removed closed session {} from game session {}", session.getId(), gameSessionId);
            }
        } catch (Exception e) {
            handleSendMessageException(session, e, gameSessionId, connections);
            result.failedCount = 1;
        }
        
        return result;
    }

    private void handleSendMessageException(WebSocketSession session, Exception e, 
                                           Long gameSessionId,
                                           Map<String, WebSocketSession> connections) {
        if (e instanceof IOException) {
            log.error("Failed to send WebSocket message to session {} in game session {}: {}", 
                    session.getId(), gameSessionId, e.getMessage());
        } else {
            log.error("Unexpected error sending message to session {} in game session {}: {}", 
                    session.getId(), gameSessionId, e.getMessage(), e);
        }
        removeSessionFromConnections(connections, session.getId());
    }

    private void removeSessionFromConnections(Map<String, WebSocketSession> connections, 
                                             String sessionId) {
        try {
            connections.remove(sessionId);
        } catch (Exception removeException) {
            log.warn("Failed to remove session {} from connections: {}", 
                    sessionId, removeException.getMessage());
        }
    }

    private void cleanupEmptyConnections(Long gameSessionId, Map<String, WebSocketSession> connections) {
        if (connections.isEmpty()) {
            sessionConnections.remove(gameSessionId);
            log.debug("Removed empty game session {} from connections map after broadcast", gameSessionId);
        }
    }

    private static class BroadcastResult {
        int sentCount = 0;
        int failedCount = 0;
        int closedCount = 0;
        int excludedCount = 0;
    }

    private static class SessionSendResult {
        int sentCount = 0;
        int failedCount = 0;
        int closedCount = 0;
    }
}
