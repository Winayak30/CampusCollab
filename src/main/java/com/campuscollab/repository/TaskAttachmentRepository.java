package com.campuscollab.repository;

import com.campuscollab.entity.TaskAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for TaskAttachment entity
 */
@Repository
public interface TaskAttachmentRepository extends JpaRepository<TaskAttachment, Long> {
    
    /**
     * Find all attachments for a specific task
     * @param taskId the task ID
     * @return list of attachments
     */
    List<TaskAttachment> findByTaskId(Long taskId);
}

// Made with Bob
