package com.example.taskman.workspace;

import com.example.taskman.workspace.dto.WorkspaceMemberResponse;
import com.example.taskman.workspace.dto.WorkspaceResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface WorkspaceMapper {

    @Mapping(source = "owner.id", target = "ownerId")
    WorkspaceResponse toResponse(Workspace workspace);

    List<WorkspaceResponse> toResponseList(List<Workspace> workspaces);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "user.avatarUrl", target = "avatarUrl")
    WorkspaceMemberResponse toMemberResponse(WorkspaceMember member);

    List<WorkspaceMemberResponse> toMemberResponseList(List<WorkspaceMember> members);
}
