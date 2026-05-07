package com.campuscollab.controller;

import com.campuscollab.dto.request.ChatMessageRequest;
import com.campuscollab.dto.response.ApiResponse;
import com.campuscollab.dto.response.ChatMessageResponse;
import com.campuscollab.entity.ChatRoom;
import com.campuscollab.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for chat and messaging endpoints
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ChatController {

    private final ChatService chatService;

    /**
     * Create a chat room for a project
     * POST /api/chat/rooms/project
     */
    @PostMapping("/rooms/project")
    public ResponseEntity<ChatRoom> createProjectChatRoom(
            @RequestParam Long projectId,
            @RequestParam String name) {
        ChatRoom chatRoom = chatService.createProjectChatRoom(projectId, name);
        return ResponseEntity.status(HttpStatus.CREATED).body(chatRoom);
    }

    /**
     * Create a direct message chat room
     * POST /api/chat/rooms/direct
     */
    @PostMapping("/rooms/direct")
    public ResponseEntity<ChatRoom> createDirectMessageRoom(@RequestParam Long userId) {
        ChatRoom chatRoom = chatService.createDirectMessageRoom(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(chatRoom);
    }

    /**
     * Create a group chat room
     * POST /api/chat/rooms/group
     */
    @PostMapping("/rooms/group")
    public ResponseEntity<ChatRoom> createGroupChatRoom(
            @RequestParam String name,
            @RequestBody List<Long> participantIds) {
        ChatRoom chatRoom = chatService.createGroupChatRoom(name, participantIds);
        return ResponseEntity.status(HttpStatus.CREATED).body(chatRoom);
    }

    /**
     * Get chat room by ID
     * GET /api/chat/rooms/{id}
     */
    @GetMapping("/rooms/{id}")
    public ResponseEntity<ChatRoom> getChatRoomById(@PathVariable Long id) {
        ChatRoom chatRoom = chatService.getChatRoomById(id);
        return ResponseEntity.ok(chatRoom);
    }

    /**
     * Get all chat rooms for current user
     * GET /api/chat/rooms/my
     */
    @GetMapping("/rooms/my")
    public ResponseEntity<List<ChatRoom>> getMyChatRooms() {
        List<ChatRoom> chatRooms = chatService.getMyChatRooms();
        return ResponseEntity.ok(chatRooms);
    }

    /**
     * Get chat rooms by project
     * GET /api/chat/rooms/project/{projectId}
     */
    @GetMapping("/rooms/project/{projectId}")
    public ResponseEntity<List<ChatRoom>> getProjectChatRooms(@PathVariable Long projectId) {
        List<ChatRoom> chatRooms = chatService.getProjectChatRooms(projectId);
        return ResponseEntity.ok(chatRooms);
    }

    /**
     * Send a message
     * POST /api/chat/rooms/{roomId}/messages
     */
    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable Long roomId,
            @Valid @RequestBody ChatMessageRequest request) {
        ChatMessageResponse message = chatService.sendMessage(roomId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    /**
     * Get messages in a chat room
     * GET /api/chat/rooms/{roomId}/messages
     */
    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getRoomMessages(@PathVariable Long roomId) {
        List<ChatMessageResponse> messages = chatService.getRoomMessages(roomId);
        return ResponseEntity.ok(messages);
    }

    /**
     * Get recent messages in a chat room
     * GET /api/chat/rooms/{roomId}/messages/recent
     */
    @GetMapping("/rooms/{roomId}/messages/recent")
    public ResponseEntity<List<ChatMessageResponse>> getRecentMessages(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "50") int limit) {
        List<ChatMessageResponse> messages = chatService.getRecentMessages(roomId, limit);
        return ResponseEntity.ok(messages);
    }

    /**
     * Delete a message
     * DELETE /api/chat/messages/{messageId}
     */
    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<ApiResponse> deleteMessage(@PathVariable Long messageId) {
        chatService.deleteMessage(messageId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Message deleted successfully")
                .build());
    }

    /**
     * Add participant to chat room
     * POST /api/chat/rooms/{roomId}/participants
     */
    @PostMapping("/rooms/{roomId}/participants")
    public ResponseEntity<ApiResponse> addParticipant(
            @PathVariable Long roomId,
            @RequestParam Long userId) {
        chatService.addParticipant(roomId, userId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Participant added successfully")
                .build());
    }

    /**
     * Remove participant from chat room
     * DELETE /api/chat/rooms/{roomId}/participants/{userId}
     */
    @DeleteMapping("/rooms/{roomId}/participants/{userId}")
    public ResponseEntity<ApiResponse> removeParticipant(
            @PathVariable Long roomId,
            @PathVariable Long userId) {
        chatService.removeParticipant(roomId, userId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Participant removed successfully")
                .build());
    }

    /**
     * Leave chat room
     * POST /api/chat/rooms/{roomId}/leave
     */
    @PostMapping("/rooms/{roomId}/leave")
    public ResponseEntity<ApiResponse> leaveChatRoom(@PathVariable Long roomId) {
        chatService.leaveChatRoom(roomId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Left chat room successfully")
                .build());
    }
}

// Made with Bob
