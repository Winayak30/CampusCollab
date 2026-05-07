package com.campuscollab.entity;

/**
 * Types of notifications
 */
public enum NotificationType {
    TASK_ASSIGNED,          // User assigned to a task
    TASK_UPDATED,           // Task details updated
    TASK_COMMENT,           // New comment on task
    COMMENT_ADDED,          // New comment added
    PROJECT_INVITE,         // Invited to join project
    PROJECT_INVITATION,     // Project invitation (alias)
    PROJECT_MEMBER_ADDED,   // New member added to project
    PROJECT_MEMBER_REMOVED, // Member removed from project
    MESSAGE_RECEIVED,       // New message received
    MENTION,                // User mentioned in comment/message
    DEADLINE_REMINDER,      // Task deadline approaching
    SYSTEM                  // System notification
}

// Made with Bob
