package com.campuscollab.repository;

import com.campuscollab.entity.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for TaskComment entity
 */
@Repository
public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {
    
    /**
     * Find all comments for a specific task
     * @param taskId the task ID
     * @return list of comments
     */
    List<TaskComment> findByTaskId(Long taskId);
    
    /**
     * Find all comments for a specific task ordered by creation date descending
     * @param taskId the task ID
     * @return list of comments ordered by creation date descending
     */
    List<TaskComment> findByTaskIdOrderByCreatedAtDesc(Long taskId);
}

// Made with Bob
