package com.example.taskman.comment.event;

import java.util.List;

public record CommentAddedEvent(
        Long commentId,
        Long taskId,
        String taskTitle,
        Long boardId,
        Long workspaceId,
        Long actorId,
        List<Long> notifyUserIds   // assignees + creator, commenter hariç
) {}
