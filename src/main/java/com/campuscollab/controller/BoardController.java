package com.campuscollab.controller;

import com.campuscollab.dto.request.BoardRequest;
import com.campuscollab.dto.response.ApiResponse;
import com.campuscollab.dto.response.BoardResponse;
import com.campuscollab.entity.BoardColumn;
import com.campuscollab.service.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Kanban board management endpoints
 */
@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class BoardController {

    private final BoardService boardService;

    /**
     * Create a new board for a project
     * POST /api/projects/{projectId}/boards
     */
    @PostMapping("/projects/{projectId}")
    public ResponseEntity<BoardResponse> createBoard(
            @PathVariable Long projectId,
            @Valid @RequestBody BoardRequest request) {
        BoardResponse board = boardService.createBoard(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(board);
    }

    /**
     * Get board by ID
     * GET /api/boards/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<BoardResponse> getBoardById(@PathVariable Long id) {
        BoardResponse board = boardService.getBoardById(id);
        return ResponseEntity.ok(board);
    }

    /**
     * Get all boards for a project
     * GET /api/projects/{projectId}/boards
     */
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<List<BoardResponse>> getBoardsByProject(@PathVariable Long projectId) {
        List<BoardResponse> boards = boardService.getBoardsByProject(projectId);
        return ResponseEntity.ok(boards);
    }

    /**
     * Update board
     * PUT /api/boards/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<BoardResponse> updateBoard(
            @PathVariable Long id,
            @Valid @RequestBody BoardRequest request) {
        BoardResponse board = boardService.updateBoard(id, request);
        return ResponseEntity.ok(board);
    }

    /**
     * Delete board
     * DELETE /api/boards/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteBoard(@PathVariable Long id) {
        boardService.deleteBoard(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Board deleted successfully")
                .build());
    }

    /**
     * Add column to board
     * POST /api/boards/{boardId}/columns
     */
    @PostMapping("/{boardId}/columns")
    public ResponseEntity<BoardColumn> addColumn(
            @PathVariable Long boardId,
            @RequestParam String name,
            @RequestParam(required = false) Integer position) {
        BoardColumn column = boardService.addColumn(boardId, name, position);
        return ResponseEntity.status(HttpStatus.CREATED).body(column);
    }

    /**
     * Update column
     * PUT /api/boards/columns/{columnId}
     */
    @PutMapping("/columns/{columnId}")
    public ResponseEntity<BoardColumn> updateColumn(
            @PathVariable Long columnId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer position) {
        BoardColumn column = boardService.updateColumn(columnId, name, position);
        return ResponseEntity.ok(column);
    }

    /**
     * Delete column
     * DELETE /api/boards/columns/{columnId}
     */
    @DeleteMapping("/columns/{columnId}")
    public ResponseEntity<ApiResponse> deleteColumn(@PathVariable Long columnId) {
        boardService.deleteColumn(columnId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Column deleted successfully")
                .build());
    }

    /**
     * Get columns for a board
     * GET /api/boards/{boardId}/columns
     */
    @GetMapping("/{boardId}/columns")
    public ResponseEntity<List<BoardColumn>> getBoardColumns(@PathVariable Long boardId) {
        List<BoardColumn> columns = boardService.getBoardColumns(boardId);
        return ResponseEntity.ok(columns);
    }

    /**
     * Reorder columns
     * PUT /api/boards/{boardId}/columns/reorder
     */
    @PutMapping("/{boardId}/columns/reorder")
    public ResponseEntity<ApiResponse> reorderColumns(
            @PathVariable Long boardId,
            @RequestBody List<Long> columnIds) {
        boardService.reorderColumns(boardId, columnIds);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Columns reordered successfully")
                .build());
    }
}

// Made with Bob
