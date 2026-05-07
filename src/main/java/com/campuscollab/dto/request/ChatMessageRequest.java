package com.campuscollab.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for chat message request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageRequest {
    
    @NotBlank(message = "Message content is required")
    private String content;
    
    private String messageType;
    
    @NotNull(message = "Chat room ID is required")
    private Long chatRoomId;
    
    // Alias method for service layer compatibility
    public String getType() {
        return messageType;
    }
}

// Made with Bob
