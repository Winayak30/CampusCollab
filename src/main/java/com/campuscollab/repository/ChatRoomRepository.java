package com.campuscollab.repository;

import com.campuscollab.entity.ChatRoom;
import com.campuscollab.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ChatRoom entity
 */
@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    
    /**
     * Find all chat rooms for a specific project
     * @param projectId the project ID
     * @return list of chat rooms
     */
    List<ChatRoom> findByProjectId(Long projectId);
    
    /**
     * Find all chat rooms where a user is a participant
     * @param user the user
     * @return list of chat rooms
     */
    List<ChatRoom> findByParticipantsContaining(User user);
    
    /**
     * Find direct message room between two users
     * @param user1Id first user ID
     * @param user2Id second user ID
     * @return Optional containing the chat room if found
     */
    @Query("SELECT cr FROM ChatRoom cr JOIN cr.participants p1 JOIN cr.participants p2 " +
           "WHERE cr.type = 'DIRECT_MESSAGE' AND p1.id = :user1Id AND p2.id = :user2Id")
    Optional<ChatRoom> findDirectMessageRoomBetweenUsers(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
}

// Made with Bob
