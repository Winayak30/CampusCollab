package com.campuscollab.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Notification entity representing user notifications
 */
@Entity
@Table(name = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Notification title is required")
    @Size(max = 255, message = "Notification title must not exceed 255 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Notification message is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType;

    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Helper methods
    public void markAsRead() {
        this.isRead = true;
    }

    public void markAsUnread() {
        this.isRead = false;
    }

    public boolean isTaskRelated() {
        return type == NotificationType.TASK_ASSIGNED 
            || type == NotificationType.TASK_UPDATED 
            || type == NotificationType.TASK_COMMENT;
    }

    public boolean isProjectRelated() {
        return type == NotificationType.PROJECT_INVITE 
            || type == NotificationType.PROJECT_MEMBER_ADDED 
            || type == NotificationType.PROJECT_MEMBER_REMOVED;
    }

    public boolean isUrgent() {
        return type == NotificationType.DEADLINE_REMINDER 
            || type == NotificationType.TASK_ASSIGNED;
    }

    public String getRecipientName() {
        return user != null ? user.getFullName() : "Unknown";
    }

    // Static factory methods for common notification types
    public static Notification createTaskAssignedNotification(User user, Long taskId, String taskTitle) {
        return Notification.builder()
                .title("Task Assigned")
                .message("You have been assigned to task: " + taskTitle)
                .type(NotificationType.TASK_ASSIGNED)
                .user(user)
                .relatedEntityId(taskId)
                .relatedEntityType("Task")
                .isRead(false)
                .build();
    }

    public static Notification createProjectInviteNotification(User user, Long projectId, String projectName) {
        return Notification.builder()
                .title("Project Invitation")
                .message("You have been invited to join project: " + projectName)
                .type(NotificationType.PROJECT_INVITE)
                .user(user)
                .relatedEntityId(projectId)
                .relatedEntityType("Project")
                .isRead(false)
                .build();
    }

    public static Notification createTaskCommentNotification(User user, Long taskId, String taskTitle, String commenterName) {
        return Notification.builder()
                .title("New Comment")
                .message(commenterName + " commented on task: " + taskTitle)
                .type(NotificationType.TASK_COMMENT)
                .user(user)
                .relatedEntityId(taskId)
                .relatedEntityType("Task")
                .isRead(false)
                .build();
    }

    public static Notification createDeadlineReminderNotification(User user, Long taskId, String taskTitle) {
        return Notification.builder()
                .title("Deadline Reminder")
                .message("Task deadline approaching: " + taskTitle)
                .type(NotificationType.DEADLINE_REMINDER)
                .user(user)
                .relatedEntityId(taskId)
                .relatedEntityType("Task")
                .isRead(false)
                .build();
    }

    // Static factory method for generic notifications
    public static Notification createNotification(User user, String title, String message, NotificationType type, Long relatedEntityId, String relatedEntityType) {
        return Notification.builder()
                .title(title)
                .message(message)
                .type(type)
                .user(user)
                .relatedEntityId(relatedEntityId)
                .relatedEntityType(relatedEntityType)
                .isRead(false)
                .build();
    }
}

// Made with Bob
