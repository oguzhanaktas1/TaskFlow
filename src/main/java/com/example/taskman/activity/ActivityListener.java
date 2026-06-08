package com.example.taskman.activity;

import com.example.taskman.comment.event.CommentAddedEvent;
import com.example.taskman.task.event.TaskAssignedEvent;
import com.example.taskman.task.event.TaskCreatedEvent;
import com.example.taskman.task.event.TaskMovedEvent;
import com.example.taskman.workspace.event.MemberAddedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

@Component
public class ActivityListener {

    private static final Logger log = LoggerFactory.getLogger(ActivityListener.class);

    private final ActivityService activityService;

    public ActivityListener(ActivityService activityService) {
        this.activityService = activityService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskCreated(TaskCreatedEvent event) {
        try {
            activityService.log(event.workspaceId(), event.boardId(), event.taskId(), event.actorId(),
                    "TASK_CREATED",
                    Map.of("taskTitle", event.taskTitle(), "columnId", event.columnId()));
        } catch (Exception e) {
            log.warn("Failed to log TASK_CREATED activity: {}", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskAssigned(TaskAssignedEvent event) {
        try {
            activityService.log(event.workspaceId(), event.boardId(), event.taskId(), event.actorId(),
                    "TASK_ASSIGNED",
                    Map.of("taskTitle", event.taskTitle(), "assigneeId", event.assigneeId()));
        } catch (Exception e) {
            log.warn("Failed to log TASK_ASSIGNED activity: {}", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTaskMoved(TaskMovedEvent event) {
        try {
            activityService.log(event.workspaceId(), event.boardId(), event.taskId(), event.actorId(),
                    "TASK_MOVED",
                    Map.of("taskTitle", event.taskTitle(),
                            "from", event.fromColumnName(),
                            "to", event.toColumnName()));
        } catch (Exception e) {
            log.warn("Failed to log TASK_MOVED activity: {}", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCommentAdded(CommentAddedEvent event) {
        try {
            activityService.log(event.workspaceId(), event.boardId(), event.taskId(), event.actorId(),
                    "COMMENT_ADDED",
                    Map.of("commentId", event.commentId(), "taskTitle", event.taskTitle()));
        } catch (Exception e) {
            log.warn("Failed to log COMMENT_ADDED activity: {}", e.getMessage());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMemberAdded(MemberAddedEvent event) {
        try {
            activityService.log(event.workspaceId(), null, null, event.actorId(),
                    "MEMBER_ADDED",
                    Map.of("newMemberId", event.newMemberId(), "workspaceName", event.workspaceName()));
        } catch (Exception e) {
            log.warn("Failed to log MEMBER_ADDED activity: {}", e.getMessage());
        }
    }
}
