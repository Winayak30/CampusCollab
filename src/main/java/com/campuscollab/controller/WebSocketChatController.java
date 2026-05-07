package com.campuscollab.controller;

import com.campuscollab.dto.request.ChatMessageRequest;
import com.campuscollab.dto.response.ChatMessageResponse;
import com.campuscollab.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * WebSocket controller for real-time chat messaging
 */
@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Send message to a chat room
     * Client sends to: /app/chat/{roomId}
     * Server broadcasts to: /topic/chat/{roomId}
     */
    @MessageMapping("/chat/{roomId}")
    @SendTo("/topic/chat/{roomId}")
    public ChatMessageResponse sendMessage(
            @DestinationVariable Long roomId,
            @Payload ChatMessageRequest request,
            SimpMessageHeaderAccessor headerAccessor) {
        
        // Save message to database and broadcast to room
        ChatMessageResponse message = chatService.sendMessage(roomId, request);
        
        return message;
    }

    /**
     * Send typing indicator
     * Client sends to: /app/chat/{roomId}/typing
     * Server broadcasts to: /topic/chat/{roomId}/typing
     */
    @MessageMapping("/chat/{roomId}/typing")
    @SendTo("/topic/chat/{roomId}/typing")
    public String sendTypingIndicator(
            @DestinationVariable Long roomId,
            @Payload String username) {
        return username + " is typing...";
    }

    /**
     * User joins chat room
     * Client sends to: /app/chat/{roomId}/join
     * Server broadcasts to: /topic/chat/{roomId}/join
     */
    @MessageMapping("/chat/{roomId}/join")
    @SendTo("/topic/chat/{roomId}/join")
    public String userJoined(
            @DestinationVariable Long roomId,
            @Payload String username) {
        return username + " joined the chat";
    }

    /**
     * User leaves chat room
     * Client sends to: /app/chat/{roomId}/leave
     * Server broadcasts to: /topic/chat/{roomId}/leave
     */
    @MessageMapping("/chat/{roomId}/leave")
    @SendTo("/topic/chat/{roomId}/leave")
    public String userLeft(
            @DestinationVariable Long roomId,
            @Payload String username) {
        return username + " left the chat";
    }

    /**
     * Send notification to specific user
     * Server sends to: /queue/notifications/{userId}
     */
    public void sendNotificationToUser(Long userId, Object notification) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                notification
        );
    }

    /**
     * Broadcast task update to project members
     * Server sends to: /topic/project/{projectId}/tasks
     */
    public void broadcastTaskUpdate(Long projectId, Object taskUpdate) {
        messagingTemplate.convertAndSend(
                "/topic/project/" + projectId + "/tasks",
                taskUpdate
        );
    }

    /**
     * Broadcast board update to project members
     * Server sends to: /topic/project/{projectId}/boards
     */
    public void broadcastBoardUpdate(Long projectId, Object boardUpdate) {
        messagingTemplate.convertAndSend(
                "/topic/project/" + projectId + "/boards",
                boardUpdate
        );
    }
}

// Made with Bob
