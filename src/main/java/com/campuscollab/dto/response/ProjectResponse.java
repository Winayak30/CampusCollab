package com.campuscollab.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for project response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private String status;
    
    private Long createdById;
    
    private String ownerName;
    
    private LocalDateTime startDate;
    
    private LocalDateTime endDate;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Alias method for service layer compatibility
    public Long getOwnerId() {
        return createdById;
    }
    
    public void setOwnerId(Long ownerId) {
        this.createdById = ownerId;
    }
}

// Made with Bob
