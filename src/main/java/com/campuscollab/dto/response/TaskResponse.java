package com.campuscollab.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for task response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    
    private Long id;
    
    private String title;
    
    private String description;
    
    private String priority;
    
    private String status;
    
    private Long boardColumnId;
    
    private String columnName;
    
    private Long assigneeId;
    
    private String assigneeName;
    
    private Long reporterId;
    
    private String reporterName;
    
    private UserResponse assignedTo;
    
    private UserResponse createdBy;
    
    private LocalDateTime dueDate;
    
    private Integer position;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Alias methods for service layer compatibility
    public Long getColumnId() {
        return boardColumnId;
    }
    
    public void setColumnId(Long columnId) {
        this.boardColumnId = columnId;
    }
}

// Made with Bob
