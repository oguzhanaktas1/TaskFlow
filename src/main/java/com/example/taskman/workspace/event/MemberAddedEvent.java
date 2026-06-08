package com.example.taskman.workspace.event;

public record MemberAddedEvent(
        Long workspaceId,
        String workspaceName,
        Long actorId,
        Long newMemberId
) {}
