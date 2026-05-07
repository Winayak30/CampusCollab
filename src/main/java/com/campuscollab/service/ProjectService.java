package com.campuscollab.service;

import com.campuscollab.dto.request.ProjectRequest;
import com.campuscollab.dto.response.ProjectResponse;
import com.campuscollab.entity.*;
import com.campuscollab.exception.BadRequestException;
import com.campuscollab.exception.ResourceNotFoundException;
import com.campuscollab.exception.UnauthorizedException;
import com.campuscollab.repository.ProjectMemberRepository;
import com.campuscollab.repository.ProjectRepository;
import com.campuscollab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for project management operations
 */
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final NotificationService notificationService;

    /**
     * Create a new project
     */
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        User currentUser = authService.getCurrentUser();

        // Create project
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(ProjectStatus.ACTIVE)
                .createdBy(currentUser)
                .build();

        project = projectRepository.save(project);

        // Add owner as project member with OWNER role
        ProjectMember ownerMember = ProjectMember.builder()
                .project(project)
                .user(currentUser)
                .role(ProjectMemberRole.OWNER)
                .build();

        projectMemberRepository.save(ownerMember);

        return mapToResponse(project);
    }

    /**
     * Get project by ID
     */
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        // Check if user has access to this project
        User currentUser = authService.getCurrentUser();
        if (!hasProjectAccess(currentUser, project)) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        return mapToResponse(project);
    }

    /**
     * Get all projects for current user
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getMyProjects() {
        User currentUser = authService.getCurrentUser();
        
        List<Project> projects = projectRepository.findByOwnerId(currentUser.getId());
        
        return projects.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get projects where user is a member
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsAsMember() {
        User currentUser = authService.getCurrentUser();
        
        List<ProjectMember> memberships = projectMemberRepository.findByUserId(currentUser.getId());
        
        return memberships.stream()
                .map(ProjectMember::getProject)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all projects (Admin only)
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        User currentUser = authService.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only admins can view all projects");
        }

        return projectRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update project
     */
    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Only owner or admin can update project
        if (!isProjectOwnerOrAdmin(currentUser, project)) {
            throw new UnauthorizedException("Only project owner or admin can update the project");
        }

        // Update fields
        if (request.getName() != null) {
            project.setName(request.getName());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }

        project = projectRepository.save(project);
        return mapToResponse(project);
    }

    /**
     * Update project status
     */
    @Transactional
    public ProjectResponse updateProjectStatus(Long projectId, ProjectStatus status) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Only owner or admin can update status
        if (!isProjectOwnerOrAdmin(currentUser, project)) {
            throw new UnauthorizedException("Only project owner or admin can update project status");
        }

        project.setStatus(status);
        project = projectRepository.save(project);
        
        return mapToResponse(project);
    }

    /**
     * Delete project
     */
    @Transactional
    public void deleteProject(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Only owner or admin can delete project
        if (!isProjectOwnerOrAdmin(currentUser, project)) {
            throw new UnauthorizedException("Only project owner or admin can delete the project");
        }

        projectRepository.delete(project);
    }

    /**
     * Add member to project
     */
    @Transactional
    public void addMember(Long projectId, Long userId, ProjectMemberRole role) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Only owner or admin can add members
        if (!isProjectOwnerOrAdmin(currentUser, project)) {
            throw new UnauthorizedException("Only project owner or admin can add members");
        }

        User userToAdd = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Check if user is already a member
        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new BadRequestException("User is already a member of this project");
        }

        // Add member
        ProjectMember member = ProjectMember.builder()
                .project(project)
                .user(userToAdd)
                .role(role)
                .build();

        projectMemberRepository.save(member);

        // Send notification
        notificationService.createNotification(
                userToAdd,
                NotificationType.PROJECT_INVITATION,
                "You have been added to project: " + project.getName(),
                "/projects/" + projectId
        );
    }

    /**
     * Remove member from project
     */
    @Transactional
    public void removeMember(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Only owner or admin can remove members
        if (!isProjectOwnerOrAdmin(currentUser, project)) {
            throw new UnauthorizedException("Only project owner or admin can remove members");
        }

        // Cannot remove the owner
        if (project.getOwner().getId().equals(userId)) {
            throw new BadRequestException("Cannot remove project owner");
        }

        ProjectMember member = projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in this project"));

        projectMemberRepository.delete(member);
    }

    /**
     * Update member role
     */
    @Transactional
    public void updateMemberRole(Long projectId, Long userId, ProjectMemberRole newRole) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Only owner can update member roles
        if (!project.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Only project owner can update member roles");
        }

        // Cannot change owner's role
        if (project.getOwner().getId().equals(userId)) {
            throw new BadRequestException("Cannot change project owner's role");
        }

        ProjectMember member = projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found in this project"));

        member.setRole(newRole);
        projectMemberRepository.save(member);
    }

    /**
     * Get project members
     */
    @Transactional(readOnly = true)
    public List<ProjectMember> getProjectMembers(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this project
        if (!hasProjectAccess(currentUser, project)) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        return projectMemberRepository.findByProjectId(projectId);
    }

    /**
     * Check if user has access to project
     */
    private boolean hasProjectAccess(User user, Project project) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (project.getOwner().getId().equals(user.getId())) {
            return true;
        }
        return projectMemberRepository.existsByProjectIdAndUserId(project.getId(), user.getId());
    }

    /**
     * Check if user is project owner or admin
     */
    private boolean isProjectOwnerOrAdmin(User user, Project project) {
        return user.getRole() == Role.ADMIN || project.getOwner().getId().equals(user.getId());
    }

    /**
     * Map Project entity to ProjectResponse DTO
     */
    private ProjectResponse mapToResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus().name())
                .createdById(project.getOwner().getId())
                .ownerName(project.getOwner().getFirstName() + " " + project.getOwner().getLastName())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}

// Made with Bob
