package com.bgs.board_game_api.common.websocket;

import com.bgs.board_game_api.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.net.URI;
import java.util.Map;

@Component
@Slf4j
@AllArgsConstructor
public class JwtWebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public boolean beforeHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                                   @NonNull WebSocketHandler wsHandler, @NonNull Map<String, Object> attributes) throws Exception {
        try {
            // Extract token from query parameters
            URI uri = request.getURI();
            String query = uri.getQuery();
            
            if (query == null || !query.contains("token=")) {
                log.warn("WebSocket connection rejected: No token in query parameters");
                response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                return false;
            }

            // Extract token from query string (format: token=...)
            String token = extractTokenFromQuery(query);
            
            if (token == null || token.isEmpty()) {
                log.warn("WebSocket connection rejected: Empty token");
                response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                return false;
            }

            // Validate token
            if (!jwtTokenProvider.validateToken(token)) {
                log.warn("WebSocket connection rejected: Invalid token");
                response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                return false;
            }

            // Extract user information from token and store in session attributes
            Claims claims = jwtTokenProvider.getClaimsFromToken(token);
            attributes.put("userEmail", claims.getSubject());
            attributes.put("userId", claims.get("userId"));
            attributes.put("username", claims.get("username"));
            
            log.info("WebSocket handshake successful for user: {}", claims.get("username"));
            return true;
            
        } catch (Exception e) {
            log.error("Error during WebSocket handshake: {}", e.getMessage(), e);
            response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                               @NonNull WebSocketHandler wsHandler, @org.springframework.lang.Nullable Exception exception) {
        // No action needed after handshake
    }

    private String extractTokenFromQuery(String query) {
        // Query format: token=eyJhbGciOiJIUzUxMiJ9...
        String[] params = query.split("&");
        for (String param : params) {
            if (param.startsWith("token=")) {
                return param.substring(6); // "token=" is 6 characters
            }
        }
        return null;
    }
}
