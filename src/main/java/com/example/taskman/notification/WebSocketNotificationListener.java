package com.example.taskman.notification;

import com.example.taskman.comment.event.CommentAddedEvent;
import com.example.taskman.task.event.TaskAssignedEvent;
import com.example.taskman.task.event.TaskMovedEvent;
import com.example.taskman.websocket.dto.WsNotificationMessage;
import com.example.taskman.workspace.event.MemberAddedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;

@Component
public class WebSocketNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationListener.class);
    private static final String NOTIFICATIONS_QUEUE = "/queue/notifications";

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotificationListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskAssigned(TaskAssignedEvent event) {
        if (event.assigneeId().equals(event.actorId())) return;
        send(event.assigneeId(), new WsNotificationMessage(
                null, NotificationType.TASK_ASSIGNED,
                "You were assigned to task: " + event.taskTitle(),
                event.workspaceId(), event.boardId(), event.taskId(),
                Instant.now()));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskMoved(TaskMovedEvent event) {
        for (Long assigneeId : event.assigneeIds()) {
            if (assigneeId.equals(event.actorId())) continue;
            send(assigneeId, new WsNotificationMessage(
                    null, NotificationType.TASK_MOVED,
                    "Task '" + event.taskTitle() + "' moved to " + event.toColumnName(),
                    event.workspaceId(), event.boardId(), event.taskId(),
                    Instant.now()));
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommentAdded(CommentAddedEvent event) {
        for (Long userId : event.notifyUserIds()) {
            send(userId, new WsNotificationMessage(
                    null, NotificationType.COMMENT_ADDED,
                    "New comment on task: " + event.taskTitle(),
                    event.workspaceId(), event.boardId(), event.taskId(),
                    Instant.now()));
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMemberAdded(MemberAddedEvent event) {
        if (event.newMemberId().equals(event.actorId())) return;
        send(event.newMemberId(), new WsNotificationMessage(
                null, NotificationType.MEMBER_ADDED,
                "You were added to workspace: " + event.workspaceName(),
                event.workspaceId(), null, null,
                Instant.now()));
    }

    private void send(Long userId, WsNotificationMessage message) {
        try {
            messagingTemplate.convertAndSendToUser(userId.toString(), NOTIFICATIONS_QUEUE, message);
        } catch (Exception e) {
            log.warn("Failed to push WS notification to userId={}: {}", userId, e.getMessage());
        }
    }
}
