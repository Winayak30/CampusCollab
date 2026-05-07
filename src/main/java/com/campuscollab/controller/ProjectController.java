package com.campuscollab.controller;

import com.campuscollab.dto.request.ProjectRequest;
import com.campuscollab.dto.response.ApiResponse;
import com.campuscollab.dto.response.ProjectResponse;
import com.campuscollab.entity.ProjectMember;
import com.campuscollab.entity.ProjectMemberRole;
import com.campuscollab.entity.ProjectStatus;
import com.campuscollab.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for project management endpoints
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProjectController {

    private final ProjectService projectService;

    /**
     * Create a new project
     * POST /api/projects
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        ProjectResponse project = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    /**
     * Get project by ID
     * GET /api/projects/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        ProjectResponse project = projectService.getProjectById(id);
        return ResponseEntity.ok(project);
    }

    /**
     * Get all projects owned by current user
     * GET /api/projects/my
     */
    @GetMapping("/my")
    public ResponseEntity<List<ProjectResponse>> getMyProjects() {
        List<ProjectResponse> projects = projectService.getMyProjects();
        return ResponseEntity.ok(projects);
    }

    /**
     * Get projects where current user is a member
     * GET /api/projects/member
     */
    @GetMapping("/member")
    public ResponseEntity<List<ProjectResponse>> getProjectsAsMember() {
        List<ProjectResponse> projects = projectService.getProjectsAsMember();
        return ResponseEntity.ok(projects);
    }

    /**
     * Get all projects (Admin only)
     * GET /api/projects
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        List<ProjectResponse> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    /**
     * Update project
     * PUT /api/projects/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest request) {
        ProjectResponse project = projectService.updateProject(id, request);
        return ResponseEntity.ok(project);
    }

    /**
     * Update project status
     * PUT /api/projects/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ProjectResponse> updateProjectStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        ProjectResponse project = projectService.updateProjectStatus(id, ProjectStatus.valueOf(status.toUpperCase()));
        return ResponseEntity.ok(project);
    }

    /**
     * Delete project
     * DELETE /api/projects/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Project deleted successfully")
                .build());
    }

    /**
     * Add member to project
     * POST /api/projects/{id}/members
     */
    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse> addMember(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestParam String role) {
        projectService.addMember(id, userId, ProjectMemberRole.valueOf(role.toUpperCase()));
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Member added successfully")
                .build());
    }

    /**
     * Remove member from project
     * DELETE /api/projects/{id}/members/{userId}
     */
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<ApiResponse> removeMember(
            @PathVariable Long id,
            @PathVariable Long userId) {
        projectService.removeMember(id, userId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Member removed successfully")
                .build());
    }

    /**
     * Update member role
     * PUT /api/projects/{id}/members/{userId}/role
     */
    @PutMapping("/{id}/members/{userId}/role")
    public ResponseEntity<ApiResponse> updateMemberRole(
            @PathVariable Long id,
            @PathVariable Long userId,
            @RequestParam String role) {
        projectService.updateMemberRole(id, userId, ProjectMemberRole.valueOf(role.toUpperCase()));
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Member role updated successfully")
                .build());
    }

    /**
     * Get project members
     * GET /api/projects/{id}/members
     */
    @GetMapping("/{id}/members")
    public ResponseEntity<List<ProjectMember>> getProjectMembers(@PathVariable Long id) {
        List<ProjectMember> members = projectService.getProjectMembers(id);
        return ResponseEntity.ok(members);
    }
}

// Made with Bob
