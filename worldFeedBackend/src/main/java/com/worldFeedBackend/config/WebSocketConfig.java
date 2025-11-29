package com.worldFeedBackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // ✅ Omogući simple broker za topic-e i queue-e
        config.enableSimpleBroker("/topic", "/queue");

        // ✅ Prefiks za aplikacione destinacije
        config.setApplicationDestinationPrefixes("/app");

        // ✅ Prefiks za user destinacije (za convertAndSendToUser)
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // ✅ WebSocket endpoint za konekciju
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*") // Za development
                .withSockJS(); // Fallback za browsere bez WebSocket

        // ✅ Alternativni endpoint bez SockJS
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*");
    }
}