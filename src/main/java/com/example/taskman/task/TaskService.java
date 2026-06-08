package com.example.taskman.task;

import com.example.taskman.board.Board;
import com.example.taskman.board.BoardColumn;
import com.example.taskman.board.BoardColumnRepository;
import com.example.taskman.board.BoardRepository;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.task.dto.*;
import com.example.taskman.task.event.TaskAssignedEvent;
import com.example.taskman.task.event.TaskCreatedEvent;
import com.example.taskman.user.User;
import com.example.taskman.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final BoardRepository boardRepository;
    private final BoardColumnRepository columnRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<TaskResponse> findByBoard(Long boardId) {
        return taskRepository.findByBoardIdWithDetails(boardId)
                .stream().map(taskMapper::toResponse).toList();
    }

    @Transactional
    public TaskResponse create(Long boardId, CreateTaskRequest req, Long actorId) {
        Board board = boardRepository.findByIdWithWorkspace(boardId)
                .orElseThrow(() -> ApiException.notFound("Board not found"));

        BoardColumn column = columnRepository.findById(req.columnId())
                .orElseThrow(() -> ApiException.notFound("Column not found"));

        if (!column.getBoard().getId().equals(boardId)) {
            throw ApiException.badRequest("Column does not belong to this board");
        }

        User creator = userRepository.findById(actorId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        double position = taskRepository.findMaxPositionByColumnId(req.columnId())
                .map(max -> max + 1024.0)
                .orElse(1024.0);

        Task task = Task.builder()
                .board(board)
                .column(column)
                .title(req.title())
                .description(req.description())
                .priority(req.priority() != null ? req.priority() : TaskPriority.MEDIUM)
                .dueDate(req.dueDate())
                .position(position)
                .createdBy(creator)
                .build();

        Task saved = taskRepository.save(task);
        eventPublisher.publishEvent(new TaskCreatedEvent(
                saved.getId(), saved.getTitle(), column.getId(),
                board.getId(), board.getWorkspace().getId(), actorId));
        return taskMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long taskId) {
        return taskMapper.toResponse(getOrThrow(taskId));
    }

    @Transactional
    public TaskResponse update(Long taskId, UpdateTaskRequest req) {
        Task task = getOrThrow(taskId);
        if (req.title() != null) task.setTitle(req.title());
        if (req.description() != null) task.setDescription(req.description());
        if (req.priority() != null) task.setPriority(req.priority());
        if (req.dueDate() != null) task.setDueDate(req.dueDate());
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long taskId) {
        taskRepository.delete(getOrThrow(taskId));
    }

    @Transactional
    public TaskResponse addAssignee(Long taskId, Long userId, Long actorId) {
        Task task = getOrThrow(taskId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        task.getAssignees().add(user);
        Task saved = taskRepository.save(task);
        eventPublisher.publishEvent(new TaskAssignedEvent(
                saved.getId(), saved.getTitle(),
                saved.getBoard().getId(), saved.getBoard().getWorkspace().getId(),
                actorId, userId));
        return taskMapper.toResponse(saved);
    }

    @Transactional
    public TaskResponse removeAssignee(Long taskId, Long userId) {
        Task task = getOrThrow(taskId);
        task.getAssignees().removeIf(u -> u.getId().equals(userId));
        return taskMapper.toResponse(taskRepository.save(task));
    }

    Task getOrThrow(Long taskId) {
        return taskRepository.findByIdWithDetails(taskId)
                .orElseThrow(() -> ApiException.notFound("Task not found"));
    }
}
