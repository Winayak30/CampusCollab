package com.campuscollab.service;

import com.campuscollab.dto.request.CommentRequest;
import com.campuscollab.dto.request.TaskRequest;
import com.campuscollab.dto.response.TaskResponse;
import com.campuscollab.entity.*;
import com.campuscollab.exception.BadRequestException;
import com.campuscollab.exception.ResourceNotFoundException;
import com.campuscollab.exception.UnauthorizedException;
import com.campuscollab.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for task management
 */
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final BoardColumnRepository boardColumnRepository;
    private final UserRepository userRepository;
    private final TaskCommentRepository taskCommentRepository;
    private final TaskAttachmentRepository taskAttachmentRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final AuthService authService;
    private final NotificationService notificationService;

    /**
     * Create a new task
     */
    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        BoardColumn column = boardColumnRepository.findById(request.getColumnId())
                .orElseThrow(() -> new ResourceNotFoundException("Column not found with id: " + request.getColumnId()));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this column's board's project
        if (!hasProjectAccess(currentUser, column.getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this project");
        }

        // Get assignee if provided
        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found with id: " + request.getAssigneeId()));
            
            // Verify assignee has access to the project
            if (!hasProjectAccess(assignee, column.getBoard().getProject())) {
                throw new BadRequestException("Assignee does not have access to this project");
            }
        }

        // Create task
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(TaskPriority.valueOf(request.getPriority().toUpperCase()))
                .status(TaskStatus.TODO)
                .dueDate(request.getDueDate())
                .boardColumn(column)
                .assignedTo(assignee)
                .createdBy(currentUser)
                .build();

        task = taskRepository.save(task);

        // Send notification to assignee
        if (assignee != null && !assignee.getId().equals(currentUser.getId())) {
            notificationService.createNotification(
                    assignee,
                    NotificationType.TASK_ASSIGNED,
                    "You have been assigned to task: " + task.getTitle(),
                    "/tasks/" + task.getId()
            );
        }

        return mapToResponse(task);
    }

    /**
     * Get task by ID
     */
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        return mapToResponse(task);
    }

    /**
     * Get tasks by column
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByColumn(Long columnId) {
        BoardColumn column = boardColumnRepository.findById(columnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found with id: " + columnId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this column's board's project
        if (!hasProjectAccess(currentUser, column.getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this board");
        }

        return taskRepository.findByColumnIdOrderByPositionAsc(columnId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get tasks assigned to current user
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> getMyTasks() {
        User currentUser = authService.getCurrentUser();
        
        return taskRepository.findByAssigneeId(currentUser.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get tasks reported by current user
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> getReportedTasks() {
        User currentUser = authService.getCurrentUser();
        
        return taskRepository.findByReporterId(currentUser.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get overdue tasks
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks() {
        User currentUser = authService.getCurrentUser();
        
        return taskRepository.findByDueDateBefore(LocalDateTime.now()).stream()
                .filter(task -> hasProjectAccess(currentUser, task.getColumn().getBoard().getProject()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update task
     */
    @Transactional
    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        // Update fields
        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getPriority() != null) {
            task.setPriority(TaskPriority.valueOf(request.getPriority().toUpperCase()));
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        // Update assignee if provided
        if (request.getAssigneeId() != null) {
            User newAssignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found with id: " + request.getAssigneeId()));
            
            // Verify assignee has access to the project
            if (!hasProjectAccess(newAssignee, task.getColumn().getBoard().getProject())) {
                throw new BadRequestException("Assignee does not have access to this project");
            }
            
            // Send notification if assignee changed
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(newAssignee.getId())) {
                task.setAssignee(newAssignee);
                
                if (!newAssignee.getId().equals(currentUser.getId())) {
                    notificationService.createNotification(
                            newAssignee,
                            NotificationType.TASK_ASSIGNED,
                            "You have been assigned to task: " + task.getTitle(),
                            "/tasks/" + task.getId()
                    );
                }
            }
        }

        task = taskRepository.save(task);
        return mapToResponse(task);
    }

    /**
     * Move task to different column
     */
    @Transactional
    public TaskResponse moveTask(Long taskId, Long newColumnId, Integer newPosition) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        BoardColumn newColumn = boardColumnRepository.findById(newColumnId)
                .orElseThrow(() -> new ResourceNotFoundException("Column not found with id: " + newColumnId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to both columns' projects
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject()) ||
            !hasProjectAccess(currentUser, newColumn.getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to move this task");
        }

        // Verify both columns belong to the same board
        if (!task.getColumn().getBoard().getId().equals(newColumn.getBoard().getId())) {
            throw new BadRequestException("Cannot move task to a column in a different board");
        }

        task.setColumn(newColumn);
        if (newPosition != null) {
            task.setPosition(newPosition);
        }

        task = taskRepository.save(task);
        return mapToResponse(task);
    }

    /**
     * Update task status
     */
    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        task.setStatus(status);
        task = taskRepository.save(task);

        // Send notification to reporter if task is completed
        if (status == TaskStatus.DONE && task.getReporter() != null && 
            !task.getReporter().getId().equals(currentUser.getId())) {
            notificationService.createNotification(
                    task.getReporter(),
                    NotificationType.TASK_UPDATED,
                    "Task completed: " + task.getTitle(),
                    "/tasks/" + task.getId()
            );
        }

        return mapToResponse(task);
    }

    /**
     * Delete task
     */
    @Transactional
    public void deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Only reporter or project admin can delete task
        if (!task.getReporter().getId().equals(currentUser.getId()) &&
            !hasProjectAdminAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("Only task reporter or project admin can delete the task");
        }

        taskRepository.delete(task);
    }

    /**
     * Add comment to task
     */
    @Transactional
    public TaskComment addComment(Long taskId, CommentRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        TaskComment comment = TaskComment.builder()
                .content(request.getContent())
                .task(task)
                .user(currentUser)
                .build();

        comment = taskCommentRepository.save(comment);

        // Send notification to task assignee and reporter
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(currentUser.getId())) {
            notificationService.createNotification(
                    task.getAssignee(),
                    NotificationType.COMMENT_ADDED,
                    currentUser.getFirstName() + " commented on task: " + task.getTitle(),
                    "/tasks/" + task.getId()
            );
        }
        if (task.getReporter() != null && !task.getReporter().getId().equals(currentUser.getId()) &&
            (task.getAssignee() == null || !task.getReporter().getId().equals(task.getAssignee().getId()))) {
            notificationService.createNotification(
                    task.getReporter(),
                    NotificationType.COMMENT_ADDED,
                    currentUser.getFirstName() + " commented on task: " + task.getTitle(),
                    "/tasks/" + task.getId()
            );
        }

        return comment;
    }

    /**
     * Get task comments
     */
    @Transactional(readOnly = true)
    public List<TaskComment> getTaskComments(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        return taskCommentRepository.findByTaskIdOrderByCreatedAtDesc(taskId);
    }

    /**
     * Delete comment
     */
    @Transactional
    public void deleteComment(Long commentId) {
        TaskComment comment = taskCommentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        User currentUser = authService.getCurrentUser();
        
        // Only comment author or project admin can delete comment
        if (!comment.getAuthor().getId().equals(currentUser.getId()) &&
            !hasProjectAdminAccess(currentUser, comment.getTask().getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("Only comment author or project admin can delete the comment");
        }

        taskCommentRepository.delete(comment);
    }

    /**
     * Add attachment to task
     */
    @Transactional
    public TaskAttachment addAttachment(Long taskId, String fileName, String fileUrl) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        TaskAttachment attachment = TaskAttachment.builder()
                .fileName(fileName)
                .filePath(fileUrl)
                .task(task)
                .uploadedBy(currentUser)
                .build();

        return taskAttachmentRepository.save(attachment);
    }

    /**
     * Get task attachments
     */
    @Transactional(readOnly = true)
    public List<TaskAttachment> getTaskAttachments(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        User currentUser = authService.getCurrentUser();
        
        // Check if user has access to this task's project
        if (!hasProjectAccess(currentUser, task.getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("You don't have access to this task");
        }

        return taskAttachmentRepository.findByTaskId(taskId);
    }

    /**
     * Delete attachment
     */
    @Transactional
    public void deleteAttachment(Long attachmentId) {
        TaskAttachment attachment = taskAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + attachmentId));

        User currentUser = authService.getCurrentUser();
        
        // Only uploader or project admin can delete attachment
        if (!attachment.getUploadedBy().getId().equals(currentUser.getId()) &&
            !hasProjectAdminAccess(currentUser, attachment.getTask().getColumn().getBoard().getProject())) {
            throw new UnauthorizedException("Only uploader or project admin can delete the attachment");
        }

        taskAttachmentRepository.delete(attachment);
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
     * Check if user has admin access to project
     */
    private boolean hasProjectAdminAccess(User user, Project project) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        if (project.getOwner().getId().equals(user.getId())) {
            return true;
        }
        
        return projectMemberRepository.findByProjectIdAndUserId(project.getId(), user.getId())
                .map(member -> member.getRole() == ProjectMemberRole.ADMIN)
                .orElse(false);
    }

    /**
     * Map Task entity to TaskResponse DTO
     */
    private TaskResponse mapToResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority().name())
                .status(task.getStatus().name())
                .position(task.getPosition())
                .dueDate(task.getDueDate())
                .boardColumnId(task.getColumn().getId())
                .columnName(task.getColumn().getName())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeName(task.getAssignee() != null ?
                        task.getAssignee().getFirstName() + " " + task.getAssignee().getLastName() : null)
                .reporterId(task.getReporter().getId())
                .reporterName(task.getReporter().getFirstName() + " " + task.getReporter().getLastName())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}

// Made with Bob
