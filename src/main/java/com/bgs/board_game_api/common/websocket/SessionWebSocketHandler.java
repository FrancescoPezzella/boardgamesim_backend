package com.bgs.board_game_api.common.websocket;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

@Component
@Slf4j
@AllArgsConstructor
public class SessionWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionManager sessionManager;

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        Map<String, Object> attributes = session.getAttributes();
        Integer userId = (Integer) attributes.get("userId");
        String username = (String) attributes.get("username");
        
        // Extract sessionId from URI path
        String uri = session.getUri() != null ? session.getUri().toString() : "";
        Long gameSessionId = extractSessionIdFromUri(uri);
        
        if (gameSessionId != null) {
            sessionManager.addSession(gameSessionId, session);
        }
        
        log.info("WebSocket connection established - User: {} (ID: {}), Game Session ID: {}, WebSocket Session: {}", 
                username, userId, gameSessionId, session.getId());
        
        super.afterConnectionEstablished(session);
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) throws Exception {
        try {
            log.info("Received message: {} from session: {}", message.getPayload(), session.getId());
            // TODO: Handle incoming messages
            super.handleTextMessage(session, message);
        } catch (Exception e) {
            log.error("Error handling WebSocket message: {}", e.getMessage(), e);
            session.close(CloseStatus.SERVER_ERROR.withReason("Error processing message"));
        }
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) throws Exception {
        Map<String, Object> attributes = session.getAttributes();
        String username = (String) attributes.get("username");
        
        // Extract sessionId from URI path to remove from manager
        String uri = session.getUri() != null ? session.getUri().toString() : "";
        Long gameSessionId = extractSessionIdFromUri(uri);
        
        if (gameSessionId != null) {
            sessionManager.removeSession(gameSessionId, session);
        }
        
        log.info("WebSocket connection closed - User: {}, Status: {}, WebSocket Session: {}", 
                username, status, session.getId());
        super.afterConnectionClosed(session, status);
    }

    @Override
    public void handleTransportError(@NonNull WebSocketSession session, @NonNull Throwable exception) throws Exception {
        log.error("WebSocket transport error for session {}: {}", session.getId(), exception.getMessage(), exception);
        super.handleTransportError(session, exception);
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
