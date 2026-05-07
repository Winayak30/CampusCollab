package com.campuscollab.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for task creation/update request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {
    
    @NotBlank(message = "Task title is required")
    @Size(max = 255, message = "Task title must not exceed 255 characters")
    private String title;
    
    private String description;
    
    private String priority;
    
    private String status;
    
    @NotNull(message = "Board column ID is required")
    private Long boardColumnId;
    
    private Long assignedToId;
    
    private LocalDateTime dueDate;
    
    private Integer position;
    
    // Alias methods for service layer compatibility
    public Long getColumnId() {
        return boardColumnId;
    }
    
    public Long getAssigneeId() {
        return assignedToId;
    }
}

// Made with Bob
