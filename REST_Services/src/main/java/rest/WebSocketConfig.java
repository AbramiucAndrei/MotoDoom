package rest;

import org.services.websockets.ContestWebsocketHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    @Bean
    public ContestWebsocketHandler createChatWebsocketHandler(){
        return new ContestWebsocketHandler();
    }


    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(createChatWebsocketHandler(), "/contestws").setAllowedOrigins("*");
        System.out.println("Registered WebSocket Handler for contestws");
    }
}
