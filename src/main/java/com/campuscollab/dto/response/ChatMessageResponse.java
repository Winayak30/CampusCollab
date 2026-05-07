package com.campuscollab.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for chat message response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {
    
    private Long id;
    
    private String content;
    
    private String messageType;
    
    private String type;
    
    private Long chatRoomId;
    
    private Long senderId;
    
    private String senderName;
    
    private LocalDateTime sentAt;
    
    private Boolean isRead;
}

// Made with Bob
