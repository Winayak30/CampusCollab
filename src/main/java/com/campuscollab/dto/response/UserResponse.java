package com.campuscollab.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for user response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    private Long id;
    
    private String email;
    
    private String firstName;
    
    private String lastName;
    
    private String role;
    
    private String department;
    
    private String enrollmentNumber;
    
    private String profilePictureUrl;
    
    private String bio;
    
    private Boolean isActive;
    
    private LocalDateTime createdAt;
}

// Made with Bob
