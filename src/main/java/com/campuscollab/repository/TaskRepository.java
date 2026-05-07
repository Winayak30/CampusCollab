package com.campuscollab.repository;

import com.campuscollab.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Task entity
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    /**
     * Find all tasks in a specific board column
     * @param boardColumnId the board column ID
     * @return list of tasks
     */
    List<Task> findByBoardColumnId(Long boardColumnId);
    
    /**
     * Find all tasks assigned to a specific user
     * @param assignedToId the user ID
     * @return list of tasks
     */
    List<Task> findByAssignedToId(Long assignedToId);
    
    /**
     * Find all tasks created by a specific user
     * @param createdById the user ID
     * @return list of tasks
     */
    List<Task> findByCreatedById(Long createdById);
    
    /**
     * Find all tasks with due date before a specific date (for overdue tasks)
     * @param dueDate the date to compare
     * @return list of tasks
     */
    List<Task> findByDueDateBefore(LocalDateTime dueDate);
    
    /**
     * Find all tasks in a specific board column ordered by position
     * @param columnId the board column ID
     * @return list of tasks ordered by position ascending
     */
    List<Task> findByColumnIdOrderByPositionAsc(Long columnId);
    
    /**
     * Find all tasks assigned to a specific user (alias method)
     * @param assigneeId the user ID
     * @return list of tasks
     */
    List<Task> findByAssigneeId(Long assigneeId);
    
    /**
     * Find all tasks created by a specific user (alias method)
     * @param reporterId the user ID
     * @return list of tasks
     */
    List<Task> findByReporterId(Long reporterId);
}

// Made with Bob
