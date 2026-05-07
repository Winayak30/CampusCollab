package com.campuscollab.service;

import com.campuscollab.dto.request.ChatMessageRequest;
import com.campuscollab.dto.response.ChatMessageResponse;
import com.campuscollab.entity.*;
import com.campuscollab.exception.BadRequestException;
import com.campuscollab.exception.ResourceNotFoundException;
import com.campuscollab.exception.UnauthorizedException;
import com.campuscollab.repository.ChatMessageRepository;
import com.campuscollab.repository.ChatRoomRepository;
import com.campuscollab.repository.ProjectMemberRepository;
import com.campuscollab.repository.ProjectRepository;
import com.campuscollab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for chat and messaging operations
 */
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final AuthService authService;
    private final NotificationService notificationService;

    /**
     * Create a chat room for a project
     */
    @Transactional
    public ChatRoom createProjectChatRoom(Long projectId, String name) {
        User currentUser = authService.getCurrentUser();
        
        // Verify user has access to the project
        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, currentUser.getId())) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        // Fetch the project entity
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        ChatRoom chatRoom = ChatRoom.builder()
                .name(name)
                .type(ChatRoomType.PROJECT)
                .project(project)
                .build();

        return chatRoomRepository.save(chatRoom);
    }

    /**
     * Create a direct message chat room between two users
     */
    @Transactional
    public ChatRoom createDirectMessageRoom(Long otherUserId) {
        User currentUser = authService.getCurrentUser();
        
        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + otherUserId));

        // Check if direct message room already exists
        Optional<ChatRoom> existingRoom = chatRoomRepository.findDirectMessageRoomBetweenUsers(
                currentUser.getId(), otherUserId);
        
        if (existingRoom.isPresent()) {
            return existingRoom.get();
        }

        // Create new direct message room
        String roomName = "DM: " + currentUser.getFirstName() + " & " + otherUser.getFirstName();
        
        ChatRoom chatRoom = ChatRoom.builder()
                .name(roomName)
                .type(ChatRoomType.DIRECT_MESSAGE)
                .build();

        chatRoom = chatRoomRepository.save(chatRoom);

        // Add both users as participants
        chatRoom.addParticipant(currentUser);
        chatRoom.addParticipant(otherUser);
        
        return chatRoomRepository.save(chatRoom);
    }

    /**
     * Create a group chat room
     */
    @Transactional
    public ChatRoom createGroupChatRoom(String name, List<Long> participantIds) {
        User currentUser = authService.getCurrentUser();

        ChatRoom chatRoom = ChatRoom.builder()
                .name(name)
                .type(ChatRoomType.GROUP)
                .build();

        chatRoom = chatRoomRepository.save(chatRoom);

        // Add creator as participant
        chatRoom.addParticipant(currentUser);

        // Add other participants
        for (Long userId : participantIds) {
            if (!userId.equals(currentUser.getId())) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
                chatRoom.addParticipant(user);
            }
        }

        return chatRoomRepository.save(chatRoom);
    }

    /**
     * Get chat room by ID
     */
    @Transactional(readOnly = true)
    public ChatRoom getChatRoomById(Long roomId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this chat room
        if (!hasRoomAccess(currentUser, chatRoom)) {
            throw new UnauthorizedException("You don't have access to this chat room");
        }

        return chatRoom;
    }

    /**
     * Get all chat rooms for current user
     */
    @Transactional(readOnly = true)
    public List<ChatRoom> getMyChatRooms() {
        User currentUser = authService.getCurrentUser();
        return chatRoomRepository.findByParticipantsContaining(currentUser);
    }

    /**
     * Get chat rooms by project
     */
    @Transactional(readOnly = true)
    public List<ChatRoom> getProjectChatRooms(Long projectId) {
        User currentUser = authService.getCurrentUser();
        
        // Verify user has access to the project
        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, currentUser.getId())) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        return chatRoomRepository.findByProjectId(projectId);
    }

    /**
     * Send a message
     */
    @Transactional
    public ChatMessageResponse sendMessage(Long roomId, ChatMessageRequest request) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this chat room
        if (!hasRoomAccess(currentUser, chatRoom)) {
            throw new UnauthorizedException("You don't have access to this chat room");
        }

        // Create message
        ChatMessage message = ChatMessage.builder()
                .content(request.getContent())
                .messageType(MessageType.valueOf(request.getType().toUpperCase()))
                .chatRoom(chatRoom)
                .sender(currentUser)
                .build();

        message = chatMessageRepository.save(message);

        // Update last message in chat room
        chatRoom.setLastMessage(message.getContent());
        chatRoomRepository.save(chatRoom);

        // Send notifications to other participants (except sender)
        for (User participant : chatRoom.getParticipants()) {
            if (!participant.getId().equals(currentUser.getId())) {
                notificationService.createNotification(
                        participant,
                        NotificationType.MESSAGE_RECEIVED,
                        currentUser.getFirstName() + " sent a message in " + chatRoom.getName(),
                        "/chat/" + roomId
                );
            }
        }

        return mapToResponse(message);
    }

    /**
     * Get messages in a chat room
     */
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getRoomMessages(Long roomId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this chat room
        if (!hasRoomAccess(currentUser, chatRoom)) {
            throw new UnauthorizedException("You don't have access to this chat room");
        }

        return chatMessageRepository.findByChatRoomIdOrderBySentAtAsc(roomId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get recent messages in a chat room
     */
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getRecentMessages(Long roomId, int limit) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this chat room
        if (!hasRoomAccess(currentUser, chatRoom)) {
            throw new UnauthorizedException("You don't have access to this chat room");
        }

        List<ChatMessage> messages = chatMessageRepository.findByChatRoomIdOrderBySentAtAsc(roomId);
        
        // Get last 'limit' messages
        int startIndex = Math.max(0, messages.size() - limit);
        return messages.subList(startIndex, messages.size()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Delete a message
     */
    @Transactional
    public void deleteMessage(Long messageId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with id: " + messageId));

        User currentUser = authService.getCurrentUser();
        
        // Only sender can delete their own message
        if (!message.getSender().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only delete your own messages");
        }

        chatMessageRepository.delete(message);
    }

    /**
     * Add participant to chat room
     */
    @Transactional
    public void addParticipant(Long roomId, Long userId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this chat room
        if (!hasRoomAccess(currentUser, chatRoom)) {
            throw new UnauthorizedException("You don't have access to this chat room");
        }

        // Only group chats can add participants
        if (chatRoom.getType() != ChatRoomType.GROUP) {
            throw new BadRequestException("Can only add participants to group chats");
        }

        User userToAdd = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Check if user is already a participant
        if (chatRoom.getParticipants().contains(userToAdd)) {
            throw new BadRequestException("User is already a participant");
        }

        chatRoom.addParticipant(userToAdd);
        chatRoomRepository.save(chatRoom);

        // Send notification
        notificationService.createNotification(
                userToAdd,
                NotificationType.MESSAGE_RECEIVED,
                "You have been added to chat: " + chatRoom.getName(),
                "/chat/" + roomId
        );
    }

    /**
     * Remove participant from chat room
     */
    @Transactional
    public void removeParticipant(Long roomId, Long userId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this chat room
        if (!hasRoomAccess(currentUser, chatRoom)) {
            throw new UnauthorizedException("You don't have access to this chat room");
        }

        // Only group chats can remove participants
        if (chatRoom.getType() != ChatRoomType.GROUP) {
            throw new BadRequestException("Can only remove participants from group chats");
        }

        User userToRemove = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        chatRoom.removeParticipant(userToRemove);
        chatRoomRepository.save(chatRoom);
    }

    /**
     * Leave chat room
     */
    @Transactional
    public void leaveChatRoom(Long roomId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat room not found with id: " + roomId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user is a participant
        if (!chatRoom.getParticipants().contains(currentUser)) {
            throw new BadRequestException("You are not a participant of this chat room");
        }

        chatRoom.removeParticipant(currentUser);
        chatRoomRepository.save(chatRoom);

        // If no participants left, delete the room
        if (chatRoom.getParticipants().isEmpty()) {
            chatRoomRepository.delete(chatRoom);
        }
    }

    /**
     * Check if user has access to chat room
     */
    private boolean hasRoomAccess(User user, ChatRoom chatRoom) {
        // Admin has access to all rooms
        if (user.getRole() == Role.ADMIN) {
            return true;
        }

        // For project rooms, check project membership
        if (chatRoom.getType() == ChatRoomType.PROJECT && chatRoom.getProjectId() != null) {
            return projectMemberRepository.existsByProjectIdAndUserId(chatRoom.getProjectId(), user.getId());
        }

        // For direct message and group rooms, check if user is a participant
        return chatRoom.getParticipants().contains(user);
    }

    /**
     * Map ChatMessage entity to ChatMessageResponse DTO
     */
    private ChatMessageResponse mapToResponse(ChatMessage message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .content(message.getContent())
                .type(message.getType())
                .chatRoomId(message.getChatRoom().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getFirstName() + " " + message.getSender().getLastName())
                .sentAt(message.getSentAt())
                .build();
    }
}

// Made with Bob
