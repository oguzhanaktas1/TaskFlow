package com.example.taskman.task;

import com.example.taskman.task.dto.TaskResponse;
import com.example.taskman.task.dto.TaskSummaryResponse;
import com.example.taskman.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface TaskMapper {

    @Mapping(source = "column.id", target = "columnId")
    TaskSummaryResponse toSummary(Task task);

    @Mapping(source = "column.id", target = "columnId")
    @Mapping(source = "board.id", target = "boardId")
    @Mapping(source = "createdBy.id", target = "createdById")
    TaskResponse toResponse(Task task);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    TaskSummaryResponse.Assignee toAssignee(User user);
}
