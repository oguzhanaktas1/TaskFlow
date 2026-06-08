package com.example.taskman.common.security;

import com.example.taskman.board.BoardRepository;
import com.example.taskman.workspace.WorkspaceMemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketAuthInterceptor.class);

    private final JwtService jwtService;
    private final BoardRepository boardRepository;
    private final WorkspaceMemberRepository memberRepository;

    public WebSocketAuthInterceptor(JwtService jwtService,
                                     BoardRepository boardRepository,
                                     WorkspaceMemberRepository memberRepository) {
        this.jwtService = jwtService;
        this.boardRepository = boardRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) return message;

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = extractToken(accessor);
            if (token != null && jwtService.isTokenValid(token)) {
                Long userId = jwtService.extractUserId(token);
                accessor.setUser(() -> userId.toString());
                log.debug("WebSocket CONNECT authenticated userId={}", userId);
            } else {
                throw new MessagingException("Missing or invalid JWT for WebSocket CONNECT");
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (destination != null && destination.startsWith("/topic/boards/")) {
                validateBoardSubscription(destination, accessor);
            }
        }

        return message;
    }

    private void validateBoardSubscription(String destination, StompHeaderAccessor accessor) {
        if (accessor.getUser() == null) {
            throw new MessagingException("Unauthenticated subscription attempt");
        }
        Long userId;
        try {
            userId = Long.parseLong(accessor.getUser().getName());
        } catch (NumberFormatException e) {
            throw new MessagingException("Invalid user principal");
        }

        Long boardId = parseBoardId(destination);
        if (boardId == null) return;

        boolean allowed = boardRepository.findByIdWithWorkspace(boardId)
                .map(board -> memberRepository.existsByWorkspaceIdAndUserId(
                        board.getWorkspace().getId(), userId))
                .orElse(false);

        if (!allowed) {
            log.warn("userId={} tried to subscribe to board {} without membership", userId, boardId);
            throw new MessagingException("Access denied to board " + boardId);
        }
    }

    private Long parseBoardId(String destination) {
        // destination format: /topic/boards/{boardId}
        try {
            String[] parts = destination.split("/");
            return Long.parseLong(parts[parts.length - 1]);
        } catch (Exception e) {
            return null;
        }
    }

    private String extractToken(StompHeaderAccessor accessor) {
        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
