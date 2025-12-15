package com.bgs.board_game_api.common.websocket;

import com.bgs.board_game_api.business.game.util.SessionWebSocketBroadcaster;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@AllArgsConstructor
public class SessionWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionManager sessionManager;
    private final SessionWebSocketBroadcaster sessionWebSocketBroadcaster;
    private final ObjectMapper objectMapper;

    private static final String USERNAME = "username";
    private static final String USER_ID = "user_Id";

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        try {
            Map<String, Object> attributes = session.getAttributes();
            Integer userId = (Integer) attributes.get(USER_ID);
            String username = (String) attributes.get(USERNAME);

            // Extract sessionId from URI path
            java.net.URI sessionUri = session.getUri();
            String uri = sessionUri != null ? sessionUri.toString() : "";
            Long gameSessionId = extractSessionIdFromUri(uri);

            if (gameSessionId == null) {
                log.warn("Failed to extract game session ID from URI: {}. Closing connection.", uri);
                session.close(CloseStatus.BAD_DATA.withReason("Invalid session ID in URI"));
                return;
            }

            if (userId == null || username == null) {
                log.warn(
                        "Missing user information in session attributes. UserId: {}, Username: {}. Closing connection.",
                        userId, username);
                session.close(CloseStatus.BAD_DATA.withReason("Missing user information"));
                return;
            }

            sessionManager.addSession(gameSessionId, session);

            log.info("WebSocket connection established - User: {} (ID: {}), Game Session ID: {}, WebSocket Session: {}",
                    username, userId, gameSessionId, session.getId());

            super.afterConnectionEstablished(session);
        } catch (Exception e) {
            log.error("Error during WebSocket connection establishment: {}", e.getMessage(), e);
            try {
                session.close(CloseStatus.SERVER_ERROR.withReason("Connection establishment failed"));
            } catch (Exception closeException) {
                log.error("Failed to close session after connection error: {}", closeException.getMessage());
            }
        }
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) {
        try {
            Map<String, Object> attributes = session.getAttributes();
            String username = (String) attributes.get(USERNAME);
            Integer userId = (Integer) attributes.get(USER_ID);
            java.net.URI sessionUri = session.getUri();
            String uri = sessionUri != null ? sessionUri.toString() : "";
            Long gameSessionId = extractSessionIdFromUri(uri);

            if (gameSessionId == null) {
                log.warn("Received message from session {} but could not extract game session ID", session.getId());
                return;
            }

            String payload = message.getPayload();
            JsonNode jsonNode = objectMapper.readTree(payload);
            String messageType = jsonNode.has("type") ? jsonNode.get("type").asText() : null;

            if ("CURSOR_POSITION".equals(messageType)) {
                handleCursorPositionMessage(jsonNode, gameSessionId, userId, username);
            } else {
                log.debug("Received unknown message type: {} from User: {}, Game Session ID: {}",
                        messageType, username, gameSessionId);
            }

            super.handleTextMessage(session, message);
        } catch (Exception e) {
            log.error("Error handling WebSocket message from session {}: {}", session.getId(), e.getMessage(), e);
            // Don't close the connection for message parsing errors - just log and continue
        }
    }

    private void handleCursorPositionMessage(JsonNode jsonNode,
            Long gameSessionId, Integer userId, String username) {
        try {
            if (!jsonNode.has("x") || !jsonNode.has("y")) {
                log.warn("Invalid cursor position message from user {}: missing x or y coordinates", username);
                return;
            }

            double x = jsonNode.get("x").asDouble();
            double y = jsonNode.get("y").asDouble();

            // Create broadcast message with user info and cursor position
            Map<String, Object> broadcastMessage = new HashMap<>();
            broadcastMessage.put("type", "CURSOR_POSITION_UPDATE");
            Map<String, Object> data = new HashMap<>();
            data.put(USER_ID, userId);
            data.put(USERNAME, username);
            data.put("x", x);
            data.put("y", y);
            broadcastMessage.put("data", data);

            String jsonMessage = objectMapper.writeValueAsString(broadcastMessage);

            // Broadcast to all players in the session (including the sender)
            sessionManager.broadcastToSession(gameSessionId, jsonMessage);

            log.debug("Broadcasted cursor position from user {} (x: {}, y: {}) to game session {}",
                    username, x, y, gameSessionId);
        } catch (Exception e) {
            log.error("Error handling cursor position message from user {}: {}", username, e.getMessage(), e);
        }
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        try {
            Map<String, Object> attributes = session.getAttributes();
            String username = (String) attributes.get(USERNAME);
            Integer userId = (Integer) attributes.get(USER_ID);

            // Extract sessionId from URI path to remove from manager
            java.net.URI sessionUri = session.getUri();
            String uri = sessionUri != null ? sessionUri.toString() : "";
            Long gameSessionId = extractSessionIdFromUri(uri);

            if (gameSessionId != null) {
                sessionManager.removeSession(gameSessionId, session);
                broadcastSessionUpdateAfterDisconnect(gameSessionId);
            } else {
                log.warn("Could not extract game session ID from URI during disconnect: {}", uri);
            }

            log.info(
                    "WebSocket connection closed - User: {} (ID: {}), Status: {}, Game Session ID: {}, WebSocket Session: {}",
                    username, userId, status, gameSessionId, session.getId());

            super.afterConnectionClosed(session, status);
        } catch (Exception e) {
            log.error("Error during WebSocket connection close: {}", e.getMessage(), e);
            // Still call super to ensure proper cleanup
            try {
                super.afterConnectionClosed(session, status);
            } catch (Exception superException) {
                log.error("Error in super.afterConnectionClosed: {}", superException.getMessage());
            }
        }
    }

    @Override
    public void handleTransportError(@NonNull WebSocketSession session, @NonNull Throwable exception) {
        try {
            Map<String, Object> attributes = session.getAttributes();
            String username = (String) attributes.get(USERNAME);
            Integer userId = (Integer) attributes.get(USER_ID);
            java.net.URI sessionUri = session.getUri();
            String uri = sessionUri != null ? sessionUri.toString() : "";
            Long gameSessionId = extractSessionIdFromUri(uri);

            log.error(
                    "WebSocket transport error - User: {} (ID: {}), Game Session ID: {}, WebSocket Session: {}, Error: {}",
                    username, userId, gameSessionId, session.getId(), exception.getMessage(), exception);

            // Try to clean up the session from manager if we have a valid game session ID
            if (gameSessionId != null) {
                removeSessionSafely(gameSessionId, session);
            }

            super.handleTransportError(session, exception);
        } catch (Exception e) {
            log.error("Error in handleTransportError: {}", e.getMessage(), e);
            // Still call super to ensure proper error handling
            try {
                super.handleTransportError(session, exception);
            } catch (Exception superException) {
                log.error("Error in super.handleTransportError: {}", superException.getMessage());
            }
        }
    }

    private void removeSessionSafely(Long gameSessionId, WebSocketSession session) {
        try {
            sessionManager.removeSession(gameSessionId, session);
        } catch (Exception removeException) {
            log.warn("Failed to remove session from manager after transport error: {}",
                    removeException.getMessage());
        }
    }

    private void broadcastSessionUpdateAfterDisconnect(Long gameSessionId) {
        // Broadcast session update to notify other players of the disconnection
        // This allows other players to see that someone's connection status changed
        try {
            sessionWebSocketBroadcaster.broadcastSessionUpdate(gameSessionId);
            log.debug("Broadcasted session update after disconnect for game session {}", gameSessionId);
        } catch (Exception broadcastException) {
            // Log but don't fail - broadcast is best-effort
            log.warn("Failed to broadcast session update after disconnect for game session {}: {}",
                    gameSessionId, broadcastException.getMessage());
        }
    }

    private Long extractSessionIdFromUri(String uri) {
        // Extract sessionId from URI like: ws://localhost:8081/ws/game/34?token=...
        try {
            int sessionIndex = uri.indexOf("/ws/game/");
            if (sessionIndex != -1) {
                int start = sessionIndex + "/ws/game/".length();
                int end = uri.indexOf("?", start);
                if (end == -1) {
                    end = uri.length();
                }
                String sessionIdStr = uri.substring(start, end);
                return Long.parseLong(sessionIdStr);
            }
        } catch (Exception e) {
            log.warn("Failed to extract sessionId from URI: {}", uri);
        }
        return null;
    }
}
