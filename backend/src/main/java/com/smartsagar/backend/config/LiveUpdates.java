package com.smartsagar.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.*;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class LiveUpdates implements WebSocketMessageBrokerConfigurer {
    public void registerStompEndpoints(StompEndpointRegistry registry) { registry.addEndpoint("/live"); }
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
        registry.enableSimpleBroker("/topic");
    }
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            public Message<?> preSend(Message<?> msg,MessageChannel channel) {
                var headers = SimpMessageHeaderAccessor.wrap(msg);
                if (headers.getMessageType()==SimpMessageType.MESSAGE) return null;
                if (headers.getMessageType()==SimpMessageType.SUBSCRIBE &&
                        !"/topic/refresh".equals(headers.getDestination())) return null;
                return msg;
            }
        });
    }
}
