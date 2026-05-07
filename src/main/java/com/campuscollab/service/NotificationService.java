package com.campuscollab.service;

import com.campuscollab.entity.Notification;
import com.campuscollab.entity.NotificationType;
import com.campuscollab.entity.User;
import com.campuscollab.exception.ResourceNotFoundException;
import com.campuscollab.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for notification management
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuthService authService;

    /**
     * Create a notification
     */
    @Transactional
    public Notification createNotification(User user, NotificationType type, String message, String link) {
        Notification notification = Notification.createNotification(user, "Notification", message, type, null, null);
        return notificationRepository.save(notification);
    }

    /**
     * Get all notifications for current user
     */
    @Transactional(readOnly = true)
    public List<Notification> getMyNotifications() {
        User currentUser = authService.getCurrentUser();
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
    }

    /**
     * Get unread notifications for current user
     */
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications() {
        User currentUser = authService.getCurrentUser();
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(currentUser.getId());
    }

    /**
     * Mark notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        User currentUser = authService.getCurrentUser();
        
        // Verify notification belongs to current user
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Notification not found");
        }

        notification.markAsRead();
        notificationRepository.save(notification);
    }

    /**
     * Mark all notifications as read for current user
     */
    @Transactional
    public void markAllAsRead() {
        User currentUser = authService.getCurrentUser();
        List<Notification> unreadNotifications = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(currentUser.getId());

        unreadNotifications.forEach(Notification::markAsRead);
        notificationRepository.saveAll(unreadNotifications);
    }

    /**
     * Delete notification
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        User currentUser = authService.getCurrentUser();
        
        // Verify notification belongs to current user
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Notification not found");
        }

        notificationRepository.delete(notification);
    }

    /**
     * Delete all notifications for current user
     */
    @Transactional
    public void deleteAllNotifications() {
        User currentUser = authService.getCurrentUser();
        List<Notification> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        
        notificationRepository.deleteAll(notifications);
    }

    /**
     * Get unread notification count
     */
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        User currentUser = authService.getCurrentUser();
        return notificationRepository.countByUserIdAndIsReadFalse(currentUser.getId());
    }
}

// Made with Bob
