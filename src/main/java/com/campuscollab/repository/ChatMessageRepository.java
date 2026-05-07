package com.campuscollab.repository;

import com.campuscollab.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for ChatMessage entity
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    /**
     * Find all messages in a chat room, ordered by sent time ascending
     * @param chatRoomId the chat room ID
     * @return list of messages ordered by sent time
     */
    List<ChatMessage> findByChatRoomIdOrderBySentAtAsc(Long chatRoomId);
    
    /**
     * Find all messages in a chat room
     * @param chatRoomId the chat room ID
     * @return list of messages
     */
    List<ChatMessage> findByChatRoomId(Long chatRoomId);
}

// Made with Bob
