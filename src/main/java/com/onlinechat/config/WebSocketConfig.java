package com.onlinechat.config;


import com.onlinechat.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtTokenProvider jwtTokenProvider;




    private final WebSocketAuthInterceptor webSocketAuthInterceptor;

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(webSocketAuthInterceptor);
    }



    // WebSocket STOMP endpoint
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .addInterceptors(new JwtHandshakeInterceptor(jwtTokenProvider))
                .setAllowedOriginPatterns("*") // بعداً می‌تونی محدود کنی
                .withSockJS(); // fallback برای مرورگرهایی که WS ندارند
    }

    // Message broker configuration
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app"); // @MessageMapping
        registry.enableSimpleBroker("/topic", "/queue");    // @SendTo و broadcast
    }


    // JWT Handshake Interceptor
        private record JwtHandshakeInterceptor(JwtTokenProvider jwtTokenProvider) implements HandshakeInterceptor {

        @Override
            public boolean beforeHandshake(org.springframework.http.server.ServerHttpRequest request,
                                           org.springframework.http.server.ServerHttpResponse response,
                                           WebSocketHandler wsHandler,
                                           Map<String, Object> attributes) throws Exception {

                String token = null;

                // توکن را از header یا queryParam بگیریم
                if (request.getHeaders().containsKey("Authorization")) {
                    String authHeader = request.getHeaders().getFirst("Authorization");
                    if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                        token = authHeader.substring(7);
                    }
                } else if (request instanceof org.springframework.http.server.ServletServerHttpRequest servletRequest) {
                    token = servletRequest.getServletRequest().getParameter("token");
                }

                if (token != null && jwtTokenProvider.validateToken(token)) {
                    String username = jwtTokenProvider.getUsernameFromToken(token);
                    attributes.put("username", username); // می‌توان بعداً در ChatController استفاده کرد
                    return true;
                }

                return false; // دسترسی غیرمجاز
            }

            @Override
            public void afterHandshake(org.springframework.http.server.ServerHttpRequest request,
                                       org.springframework.http.server.ServerHttpResponse response,
                                       WebSocketHandler wsHandler,
                                       Exception exception) {
                // چیزی نیاز نیست فعلاً
            }
        }












}
