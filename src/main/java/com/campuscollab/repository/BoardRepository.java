package com.campuscollab.repository;

import com.campuscollab.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Board entity
 */
@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {
    
    /**
     * Find all boards belonging to a specific project
     * @param projectId the project ID
     * @return list of boards
     */
    List<Board> findByProjectId(Long projectId);
}

// Made with Bob
