package com.example.taskman.comment;

import com.example.taskman.comment.dto.CommentResponse;
import com.example.taskman.comment.dto.CreateCommentRequest;
import com.example.taskman.comment.dto.UpdateCommentRequest;
import com.example.taskman.comment.event.CommentAddedEvent;
import com.example.taskman.common.exception.ApiException;
import com.example.taskman.task.Task;
import com.example.taskman.task.TaskRepository;
import com.example.taskman.user.User;
import com.example.taskman.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<CommentResponse> findByTask(Long taskId) {
        return commentMapper.toResponseList(commentRepository.findByTaskIdWithAuthor(taskId));
    }

    @Transactional
    public CommentResponse create(Long taskId, CreateCommentRequest req, Long actorId) {
        Task task = taskRepository.findByIdWithDetails(taskId)
                .orElseThrow(() -> ApiException.notFound("Task not found"));
        User author = userRepository.findById(actorId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        Comment comment = Comment.builder()
                .task(task)
                .author(author)
                .content(req.content())
                .build();
        Comment saved = commentRepository.save(comment);

        List<Long> notifyIds = task.getAssignees().stream()
                .map(u -> u.getId())
                .filter(id -> !id.equals(actorId))
                .collect(Collectors.toList());
        if (task.getCreatedBy() != null && !task.getCreatedBy().getId().equals(actorId)) {
            notifyIds.add(task.getCreatedBy().getId());
        }
        if (!notifyIds.isEmpty()) {
            eventPublisher.publishEvent(new CommentAddedEvent(
                    saved.getId(), task.getId(), task.getTitle(),
                    task.getBoard().getId(), task.getBoard().getWorkspace().getId(),
                    actorId, notifyIds));
        }

        return commentMapper.toResponse(saved);
    }

    @Transactional
    public CommentResponse update(Long commentId, UpdateCommentRequest req, Long actorId) {
        Comment comment = getOrThrow(commentId);
        if (!comment.getAuthor().getId().equals(actorId)) {
            throw ApiException.forbidden("You can only edit your own comments");
        }
        comment.setContent(req.content());
        return commentMapper.toResponse(commentRepository.save(comment));
    }

    @Transactional
    public void delete(Long commentId, Long actorId) {
        Comment comment = getOrThrow(commentId);
        if (!comment.getAuthor().getId().equals(actorId)) {
            throw ApiException.forbidden("You can only delete your own comments");
        }
        commentRepository.delete(comment);
    }

    private Comment getOrThrow(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Comment not found"));
    }
}
