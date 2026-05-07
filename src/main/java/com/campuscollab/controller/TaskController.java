package com.campuscollab.controller;

import com.campuscollab.dto.request.CommentRequest;
import com.campuscollab.dto.request.TaskRequest;
import com.campuscollab.dto.response.ApiResponse;
import com.campuscollab.dto.response.TaskResponse;
import com.campuscollab.entity.TaskAttachment;
import com.campuscollab.entity.TaskComment;
import com.campuscollab.entity.TaskStatus;
import com.campuscollab.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for task management endpoints
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class TaskController {

    private final TaskService taskService;

    /**
     * Create a new task
     * POST /api/tasks
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        TaskResponse task = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    /**
     * Get task by ID
     * GET /api/tasks/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * Get tasks by column
     * GET /api/columns/{columnId}/tasks
     */
    @GetMapping("/columns/{columnId}")
    public ResponseEntity<List<TaskResponse>> getTasksByColumn(@PathVariable Long columnId) {
        List<TaskResponse> tasks = taskService.getTasksByColumn(columnId);
        return ResponseEntity.ok(tasks);
    }

    /**
     * Get tasks assigned to current user
     * GET /api/tasks/my
     */
    @GetMapping("/my")
    public ResponseEntity<List<TaskResponse>> getMyTasks() {
        List<TaskResponse> tasks = taskService.getMyTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * Get tasks reported by current user
     * GET /api/tasks/reported
     */
    @GetMapping("/reported")
    public ResponseEntity<List<TaskResponse>> getReportedTasks() {
        List<TaskResponse> tasks = taskService.getReportedTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * Get overdue tasks
     * GET /api/tasks/overdue
     */
    @GetMapping("/overdue")
    public ResponseEntity<List<TaskResponse>> getOverdueTasks() {
        List<TaskResponse> tasks = taskService.getOverdueTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * Update task
     * PUT /api/tasks/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        TaskResponse task = taskService.updateTask(id, request);
        return ResponseEntity.ok(task);
    }

    /**
     * Move task to different column
     * PUT /api/tasks/{id}/move
     */
    @PutMapping("/{id}/move")
    public ResponseEntity<TaskResponse> moveTask(
            @PathVariable Long id,
            @RequestParam Long columnId,
            @RequestParam(required = false) Integer position) {
        TaskResponse task = taskService.moveTask(id, columnId, position);
        return ResponseEntity.ok(task);
    }

    /**
     * Update task status
     * PUT /api/tasks/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        TaskResponse task = taskService.updateTaskStatus(id, TaskStatus.valueOf(status.toUpperCase()));
        return ResponseEntity.ok(task);
    }

    /**
     * Delete task
     * DELETE /api/tasks/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Task deleted successfully")
                .build());
    }

    /**
     * Add comment to task
     * POST /api/tasks/{id}/comments
     */
    @PostMapping("/{id}/comments")
    public ResponseEntity<TaskComment> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        TaskComment comment = taskService.addComment(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    /**
     * Get task comments
     * GET /api/tasks/{id}/comments
     */
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<TaskComment>> getTaskComments(@PathVariable Long id) {
        List<TaskComment> comments = taskService.getTaskComments(id);
        return ResponseEntity.ok(comments);
    }

    /**
     * Delete comment
     * DELETE /api/tasks/comments/{commentId}
     */
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse> deleteComment(@PathVariable Long commentId) {
        taskService.deleteComment(commentId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Comment deleted successfully")
                .build());
    }

    /**
     * Add attachment to task
     * POST /api/tasks/{id}/attachments
     */
    @PostMapping("/{id}/attachments")
    public ResponseEntity<TaskAttachment> addAttachment(
            @PathVariable Long id,
            @RequestParam String fileName,
            @RequestParam String fileUrl) {
        TaskAttachment attachment = taskService.addAttachment(id, fileName, fileUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(attachment);
    }

    /**
     * Get task attachments
     * GET /api/tasks/{id}/attachments
     */
    @GetMapping("/{id}/attachments")
    public ResponseEntity<List<TaskAttachment>> getTaskAttachments(@PathVariable Long id) {
        List<TaskAttachment> attachments = taskService.getTaskAttachments(id);
        return ResponseEntity.ok(attachments);
    }

    /**
     * Delete attachment
     * DELETE /api/tasks/attachments/{attachmentId}
     */
    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<ApiResponse> deleteAttachment(@PathVariable Long attachmentId) {
        taskService.deleteAttachment(attachmentId);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Attachment deleted successfully")
                .build());
    }
}

// Made with Bob
