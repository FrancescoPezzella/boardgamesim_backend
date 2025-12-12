package com.bgs.board_game_api.common.websocket;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@AllArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final SessionWebSocketHandler sessionWebSocketHandler;
    private final JwtWebSocketHandshakeInterceptor jwtWebSocketHandshakeInterceptor;

    @Override
    public void registerWebSocketHandlers(@NonNull WebSocketHandlerRegistry registry) {
        if (sessionWebSocketHandler == null || jwtWebSocketHandshakeInterceptor == null) {
            throw new IllegalStateException("WebSocket handler or interceptor is null");
        }
        registry.addHandler(sessionWebSocketHandler, "/ws/game/{sessionId}")
                .addInterceptors(jwtWebSocketHandshakeInterceptor)
                .setAllowedOrigins("http://localhost:5173", "http://localhost:3000");
    }
}
