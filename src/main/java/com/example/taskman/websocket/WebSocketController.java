package com.example.taskman.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;
import java.util.Map;

@Controller
public class WebSocketController {

    /** Client sends to /app/ping, gets back a pong on /topic/pong — useful for connection health checks. */
    @MessageMapping("/ping")
    @SendTo("/topic/pong")
    public Map<String, Object> ping(Principal principal) {
        return Map.of(
                "userId", principal != null ? principal.getName() : "anonymous",
                "ts", Instant.now().toEpochMilli()
        );
    }
}
