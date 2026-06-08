package com.example.taskman.workspace.dto;

import com.example.taskman.workspace.WorkspaceRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(@NotNull WorkspaceRole role) {}
