package com.krikbuzz.config;

import com.krikbuzz.websocket.LiveWebSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final LiveWebSocketHandler handler;
    private final String frontendOrigin;

    public WebSocketConfig(LiveWebSocketHandler handler, @Value("${app.frontend-origin}") String frontendOrigin) {
        this.handler = handler;
        this.frontendOrigin = frontendOrigin;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws").setAllowedOriginPatterns(
            frontendOrigin, "https://*.app.github.dev");
    }
}
