package com.campuscollab.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for board response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardResponse {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private Long projectId;
    
    private String projectName;
    
    private LocalDateTime createdAt;
}

// Made with Bob
