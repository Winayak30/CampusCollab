package com.campuscollab.repository;

import com.campuscollab.entity.BoardColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for BoardColumn entity
 */
@Repository
public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {
    
    /**
     * Find all columns of a specific board, ordered by position
     * @param boardId the board ID
     * @return list of board columns ordered by position
     */
    List<BoardColumn> findByBoardIdOrderByPositionAsc(Long boardId);
}

// Made with Bob
