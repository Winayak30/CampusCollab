package com.campuscollab.repository;

import com.campuscollab.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Notification entity
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * Find all unread notifications for a specific user
     * @param userId the user ID
     * @return list of unread notifications
     */
    List<Notification> findByUserIdAndIsReadFalse(Long userId);
    
    /**
     * Find all notifications for a specific user
     * @param userId the user ID
     * @return list of notifications
     */
    List<Notification> findByUserId(Long userId);
    
    /**
     * Find all notifications for a specific user ordered by creation date
     * @param userId the user ID
     * @return list of notifications ordered by creation date descending
     */
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find all unread notifications for a specific user ordered by creation date
     * @param userId the user ID
     * @return list of unread notifications ordered by creation date descending
     */
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    /**
     * Count unread notifications for a specific user
     * @param userId the user ID
     * @return count of unread notifications
     */
    long countByUserIdAndIsReadFalse(Long userId);
}

// Made with Bob
