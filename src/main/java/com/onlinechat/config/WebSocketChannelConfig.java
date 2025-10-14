package com.onlinechat.config;

import com.onlinechat.security.CustomUserDetailsService;
import com.onlinechat.security.jwt.JwtTokenProvider;
import com.onlinechat.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebSocketChannelConfig implements WebSocketMessageBrokerConfigurer {

 //   private final @Lazy ChatRoomService chatRoomService;
    private final JwtTokenProvider jwtTokenProvider;
    //private final CustomUserDetailsService customUserDetailsService;
    private final JwtChannelInterceptor jwtChannelInterceptor;


    /*@Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new CustomChannelInterceptor(chatRoomService, jwtTokenProvider, customUserDetailsService, chatRoomService, jwtTokenProvider, customUserDetailsService));
    }*/

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(jwtChannelInterceptor);
    }




}
