package com.campuscollab.service;

import com.campuscollab.dto.request.BoardRequest;
import com.campuscollab.dto.response.BoardResponse;
import com.campuscollab.entity.*;
import com.campuscollab.exception.BadRequestException;
import com.campuscollab.exception.ResourceNotFoundException;
import com.campuscollab.exception.UnauthorizedException;
import com.campuscollab.repository.BoardColumnRepository;
import com.campuscollab.repository.BoardRepository;
import com.campuscollab.repository.ProjectMemberRepository;
import com.campuscollab.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Kanban board management
 */
@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository boardRepository;
    private final BoardColumnRepository boardColumnRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final AuthService authService;

    /**
     * Create a new board for a project
     */
    @Transactional
    public BoardResponse createBoard(Long projectId, BoardRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this project
        if (!hasProjectAccess(currentUser, project)) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        // Check if user has permission to create board (OWNER or ADMIN)
        if (!hasProjectAdminAccess(currentUser, project)) {
            throw new UnauthorizedException("Only project owner or admin can create boards");
        }

        // Create board
        Board board = Board.builder()
                .name(request.getName())
                .description(request.getDescription())
                .project(project)
                .build();

        board = boardRepository.save(board);

        // Create default columns
        createDefaultColumns(board);

        return mapToResponse(board);
    }

    /**
     * Get board by ID
     */
    @Transactional(readOnly = true)
    public BoardResponse getBoardById(Long boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id: " + boardId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this board's project
        if (!hasProjectAccess(currentUser, board.getProject())) {
            throw new UnauthorizedException("You don't have access to this board");
        }

        return mapToResponse(board);
    }

    /**
     * Get all boards for a project
     */
    @Transactional(readOnly = true)
    public List<BoardResponse> getBoardsByProject(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this project
        if (!hasProjectAccess(currentUser, project)) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        return boardRepository.findByProjectId(projectId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update board
     */
    @Transactional
    public BoardResponse updateBoard(Long boardId, BoardRequest request) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id: " + boardId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has admin access to this board's project
        if (!hasProjectAdminAccess(currentUser, board.getProject())) {
            throw new UnauthorizedException("Only project owner or admin can update boards");
        }

        // Update fields
        if (request.getName() != null) {
            board.setName(request.getName());
        }
        if (request.getDescription() != null) {
            board.setDescription(request.getDescription());
        }

        board = boardRepository.save(board);
        return mapToResponse(board);
    }

    /**
     * Delete board
     */
    @Transactional
    public void deleteBoard(Long boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id: " + boardId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has admin access to this board's project
        if (!hasProjectAdminAccess(currentUser, board.getProject())) {
            throw new UnauthorizedException("Only project owner or admin can delete boards");
        }

        boardRepository.delete(board);
    }

    /**
     * Add column to board
     */
    @Transactional
    public BoardColumn addColumn(Long boardId, String columnName, Integer position) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id: " + boardId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has admin access to this board's project
        if (!hasProjectAdminAccess(currentUser, board.getProject())) {
            throw new UnauthorizedException("Only project owner or admin can add columns");
        }

        // If position not provided, add at the end
        if (position == null) {
            List<BoardColumn> columns = boardColumnRepository.findByBoardIdOrderByPositionAsc(boardId);
            position = columns.isEmpty() ? 0 : columns.get(columns.size() - 1).getPosition() + 1;
        }

        BoardColumn column = BoardColumn.builder()
                .name(columnName)
                .position(position)
                .board(board)
                .build();

        return boardColumnRepository.save(column);
    }

    /**
     * Update column
     */
    @Transactional
    public BoardColumn updateColumn(Long columnId, String newName, Integer newPosition) {
        BoardColumn column = boardColumnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found with id: " + columnId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has admin access to this column's board's project
        if (!hasProjectAdminAccess(currentUser, column.getBoard().getProject())) {
            throw new UnauthorizedException("Only project owner or admin can update columns");
        }

        if (newName != null) {
            column.setName(newName);
        }
        if (newPosition != null) {
            column.setPosition(newPosition);
        }

        return boardColumnRepository.save(column);
    }

    /**
     * Delete column
     */
    @Transactional
    public void deleteColumn(Long columnId) {
        BoardColumn column = boardColumnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found with id: " + columnId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has admin access to this column's board's project
        if (!hasProjectAdminAccess(currentUser, column.getBoard().getProject())) {
            throw new UnauthorizedException("Only project owner or admin can delete columns");
        }

        // Check if column has tasks
        if (!column.getTasks().isEmpty()) {
            throw new BadRequestException("Cannot delete column with tasks. Move or delete tasks first.");
        }

        boardColumnRepository.delete(column);
    }

    /**
     * Get columns for a board
     */
    @Transactional(readOnly = true)
    public List<BoardColumn> getBoardColumns(Long boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id: " + boardId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this board's project
        if (!hasProjectAccess(currentUser, board.getProject())) {
            throw new UnauthorizedException("You don't have access to this board");
        }

        return boardColumnRepository.findByBoardIdOrderByPositionAsc(boardId);
    }

    /**
     * Reorder columns
     */
    @Transactional
    public void reorderColumns(Long boardId, List<Long> columnIds) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board not found with id: " + boardId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has admin access to this board's project
        if (!hasProjectAdminAccess(currentUser, board.getProject())) {
            throw new UnauthorizedException("Only project owner or admin can reorder columns");
        }

        // Update positions
        for (int i = 0; i < columnIds.size(); i++) {
            Long columnId = columnIds.get(i);
            BoardColumn column = boardColumnRepository.findById(columnId)
                    .orElseThrow(() -> new ResourceNotFoundException("Column not found with id: " + columnId));
            
            // Verify column belongs to this board
            if (!column.getBoard().getId().equals(boardId)) {
                throw new BadRequestException("Column " + columnId + " does not belong to board " + boardId);
            }
            
            column.setPosition(i);
            boardColumnRepository.save(column);
        }
    }

    /**
     * Create default columns for a new board
     */
    private void createDefaultColumns(Board board) {
        String[] defaultColumns = {"To Do", "In Progress", "Review", "Done"};
        
        for (int i = 0; i < defaultColumns.length; i++) {
            BoardColumn column = BoardColumn.builder()
                    .name(defaultColumns[i])
                    .position(i)
                    .board(board)
                    .build();
            boardColumnRepository.save(column);
        }
    }

    /**
     * Check if user has access to project
     */
    private boolean hasProjectAccess(User user, Project project) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (project.getOwner().getId().equals(user.getId())) {
            return true;
        }
        return projectMemberRepository.existsByProjectIdAndUserId(project.getId(), user.getId());
    }

    /**
     * Check if user has admin access to project (OWNER or ADMIN role)
     */
    private boolean hasProjectAdminAccess(User user, Project project) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (project.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        // Check if user is project admin
        return projectMemberRepository.findByProjectIdAndUserId(project.getId(), user.getId())
                .map(member -> member.getRole() == ProjectMemberRole.ADMIN)
                .orElse(false);
    }

    /**
     * Map Board entity to BoardResponse DTO
     */
    private BoardResponse mapToResponse(Board board) {
        return BoardResponse.builder()
                .id(board.getId())
                .name(board.getName())
                .description(board.getDescription())
                .projectId(board.getProject().getId())
                .projectName(board.getProject().getName())
                .createdAt(board.getCreatedAt())
                .build();
    }
}

// Made with Bob
