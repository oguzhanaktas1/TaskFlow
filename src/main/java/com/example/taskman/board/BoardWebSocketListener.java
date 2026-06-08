package com.example.taskman.board;

import com.example.taskman.comment.event.CommentAddedEvent;
import com.example.taskman.task.event.TaskAssignedEvent;
import com.example.taskman.task.event.TaskCreatedEvent;
import com.example.taskman.task.event.TaskMovedEvent;
import com.example.taskman.websocket.dto.BoardUpdateMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

@Component
public class BoardWebSocketListener {

    private static final Logger log = LoggerFactory.getLogger(BoardWebSocketListener.class);

    private final SimpMessagingTemplate messagingTemplate;

    public BoardWebSocketListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskCreated(TaskCreatedEvent event) {
        broadcast(event.boardId(), new BoardUpdateMessage("TASK_CREATED", Map.of(
                "taskId", event.taskId(),
                "taskTitle", event.taskTitle(),
                "columnId", event.columnId(),
                "actorId", event.actorId()
        )));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskMoved(TaskMovedEvent event) {
        broadcast(event.boardId(), new BoardUpdateMessage("TASK_MOVED", Map.of(
                "taskId", event.taskId(),
                "taskTitle", event.taskTitle(),
                "fromColumnId", event.fromColumnId(),
                "toColumnId", event.toColumnId(),
                "actorId", event.actorId()
        )));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskAssigned(TaskAssignedEvent event) {
        broadcast(event.boardId(), new BoardUpdateMessage("TASK_ASSIGNED", Map.of(
                "taskId", event.taskId(),
                "taskTitle", event.taskTitle(),
                "assigneeId", event.assigneeId(),
                "actorId", event.actorId()
        )));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommentAdded(CommentAddedEvent event) {
        broadcast(event.boardId(), new BoardUpdateMessage("COMMENT_ADDED", Map.of(
                "commentId", event.commentId(),
                "taskId", event.taskId(),
                "taskTitle", event.taskTitle(),
                "actorId", event.actorId()
        )));
    }

    private void broadcast(Long boardId, BoardUpdateMessage message) {
        try {
            messagingTemplate.convertAndSend("/topic/boards/" + boardId, message);
        } catch (Exception e) {
            log.warn("Failed to broadcast board update boardId={}: {}", boardId, e.getMessage());
        }
    }
}
