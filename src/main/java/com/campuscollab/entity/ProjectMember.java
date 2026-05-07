package com.campuscollab.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * ProjectMember entity representing project membership with roles
 * Junction table between User and Project with additional role information
 */
@Entity
@Table(name = "project_members", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"project_id", "user_id"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProjectMemberRole role = ProjectMemberRole.MEMBER;

    @CreatedDate
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    // Helper methods
    public boolean isOwner() {
        return role == ProjectMemberRole.OWNER;
    }

    public boolean isAdmin() {
        return role == ProjectMemberRole.ADMIN;
    }

    public boolean isMember() {
        return role == ProjectMemberRole.MEMBER;
    }

    public boolean isViewer() {
        return role == ProjectMemberRole.VIEWER;
    }

    public boolean canManageProject() {
        return role == ProjectMemberRole.OWNER || role == ProjectMemberRole.ADMIN;
    }

    public boolean canEditContent() {
        return role != ProjectMemberRole.VIEWER;
    }
}

// Made with Bob
