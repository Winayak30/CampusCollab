package com.campuscollab.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for board creation/update request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoardRequest {
    
    @NotBlank(message = "Board name is required")
    @Size(max = 255, message = "Board name must not exceed 255 characters")
    private String name;
    
    private String description;
    
    @NotNull(message = "Project ID is required")
    private Long projectId;
}

// Made with Bob
