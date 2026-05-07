package com.campuscollab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ChatRoom entity representing chat rooms for real-time communication
 */
@Entity
@Table(name = "chat_rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Chat room name is required")
    @Size(max = 255, message = "Chat room name must not exceed 255 characters")
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ChatRoomType type = ChatRoomType.PROJECT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Relationships
    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sentAt DESC")
    @JsonIgnore
    @Builder.Default
    private List<ChatMessage> messages = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "chat_room_participants",
        joinColumns = @JoinColumn(name = "chat_room_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @Builder.Default
    private Set<User> participants = new HashSet<>();

    @Column(name = "last_message")
    private String lastMessage;

    // Helper methods
    public void addMessage(ChatMessage message) {
        messages.add(message);
        message.setChatRoom(this);
    }

    public void removeMessage(ChatMessage message) {
        messages.remove(message);
        message.setChatRoom(null);
    }

    public int getMessageCount() {
        return messages.size();
    }

    public long getUnreadMessageCount() {
        return messages.stream()
                .filter(message -> !message.getIsRead())
                .count();
    }

    public ChatMessage getLastMessage() {
        return messages.isEmpty() ? null : messages.get(0);
    }

    public boolean isProjectChat() {
        return type == ChatRoomType.PROJECT;
    }

    public boolean isDirectChat() {
        return type == ChatRoomType.DIRECT_MESSAGE;
    }

    public boolean isGroupChat() {
        return type == ChatRoomType.GROUP;
    }

    // Additional helper methods for service layer compatibility
    public Long getProjectId() {
        return project != null ? project.getId() : null;
    }

    public void addParticipant(User user) {
        participants.add(user);
    }

    public void removeParticipant(User user) {
        participants.remove(user);
    }

    public void setLastMessage(String message) {
        this.lastMessage = message;
    }
}

// Made with Bob
