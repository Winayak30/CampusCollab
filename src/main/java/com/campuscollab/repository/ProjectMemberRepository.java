package com.campuscollab.repository;

import com.campuscollab.entity.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ProjectMember entity
 */
@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
    
    /**
     * Find all members of a specific project
     * @param projectId the project ID
     * @return list of project members
     */
    List<ProjectMember> findByProjectId(Long projectId);
    
    /**
     * Find all projects a user is a member of
     * @param userId the user ID
     * @return list of project memberships
     */
    List<ProjectMember> findByUserId(Long userId);
    
    /**
     * Find a specific project membership
     * @param projectId the project ID
     * @param userId the user ID
     * @return Optional containing the project member if found
     */
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);
    
    /**
     * Check if a user is a member of a specific project
     * @param projectId the project ID
     * @param userId the user ID
     * @return true if the user is a member, false otherwise
     */
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
}

// Made with Bob
