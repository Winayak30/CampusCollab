package com.campuscollab.repository;

import com.campuscollab.entity.Project;
import com.campuscollab.entity.ProjectStatus;
import com.campuscollab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Project entity
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    /**
     * Find all projects created by a specific user
     * @param createdBy the user who created the projects
     * @return list of projects
     */
    List<Project> findByCreatedBy(User createdBy);
    
    /**
     * Find all projects with a specific status
     * @param status the project status
     * @return list of projects
     */
    List<Project> findByStatus(ProjectStatus status);
    
    /**
     * Find all projects created by a specific user (by user ID)
     * @param ownerId the user ID
     * @return list of projects
     */
    List<Project> findByOwnerId(Long ownerId);
}

// Made with Bob
