package com.example.taskman.notification;

import com.example.taskman.comment.event.CommentAddedEvent;
import com.example.taskman.task.event.TaskAssignedEvent;
import com.example.taskman.task.event.TaskMovedEvent;
import com.example.taskman.user.UserService;
import com.example.taskman.workspace.event.MemberAddedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationListener(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskAssigned(TaskAssignedEvent event) {
        if (event.assigneeId().equals(event.actorId())) return;
        try {
            var user = userService.getOrThrow(event.assigneeId());
            notificationService.save(user, NotificationType.TASK_ASSIGNED,
                    "You were assigned to task: " + event.taskTitle(),
                    event.workspaceId(), event.boardId(), event.taskId());
        } catch (Exception e) {
            log.warn("Failed to create TASK_ASSIGNED notification: {}", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskMoved(TaskMovedEvent event) {
        for (Long assigneeId : event.assigneeIds()) {
            if (assigneeId.equals(event.actorId())) continue;
            try {
                var user = userService.getOrThrow(assigneeId);
                notificationService.save(user, NotificationType.TASK_MOVED,
                        "Task '" + event.taskTitle() + "' moved to " + event.toColumnName(),
                        event.workspaceId(), event.boardId(), event.taskId());
            } catch (Exception e) {
                log.warn("Failed to create TASK_MOVED notification for user {}: {}", assigneeId, e.getMessage());
            }
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommentAdded(CommentAddedEvent event) {
        for (Long userId : event.notifyUserIds()) {
            try {
                var user = userService.getOrThrow(userId);
                notificationService.save(user, NotificationType.COMMENT_ADDED,
                        "New comment on task: " + event.taskTitle(),
                        event.workspaceId(), event.boardId(), event.taskId());
            } catch (Exception e) {
                log.warn("Failed to create COMMENT_ADDED notification for user {}: {}", userId, e.getMessage());
            }
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMemberAdded(MemberAddedEvent event) {
        if (event.newMemberId().equals(event.actorId())) return;
        try {
            var user = userService.getOrThrow(event.newMemberId());
            notificationService.save(user, NotificationType.MEMBER_ADDED,
                    "You were added to workspace: " + event.workspaceName(),
                    event.workspaceId(), null, null);
        } catch (Exception e) {
            log.warn("Failed to create MEMBER_ADDED notification: {}", e.getMessage());
        }
    }
}
