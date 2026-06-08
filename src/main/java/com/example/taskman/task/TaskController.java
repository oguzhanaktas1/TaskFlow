package com.example.taskman.task;

import com.example.taskman.common.response.ApiResponse;
import com.example.taskman.common.security.SecurityUtils;
import com.example.taskman.task.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskMoveService taskMoveService;

    @GetMapping("/api/v1/boards/{boardId}/tasks")
    @PreAuthorize("@accessGuard.canAccessBoard(#boardId)")
    public ApiResponse<List<TaskResponse>> list(@PathVariable Long boardId) {
        return ApiResponse.ok(taskService.findByBoard(boardId));
    }

    @PostMapping("/api/v1/boards/{boardId}/tasks")
    @PreAuthorize("@accessGuard.canAccessBoard(#boardId)")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TaskResponse> create(@PathVariable Long boardId,
                                             @Valid @RequestBody CreateTaskRequest req) {
        return ApiResponse.ok(taskService.create(boardId, req, SecurityUtils.currentUserId()));
    }

    @GetMapping("/api/v1/tasks/{id}")
    @PreAuthorize("@accessGuard.canAccessTask(#id)")
    public ApiResponse<TaskResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(taskService.findById(id));
    }

    @PatchMapping("/api/v1/tasks/{id}")
    @PreAuthorize("@accessGuard.canAccessTask(#id)")
    public ApiResponse<TaskResponse> update(@PathVariable Long id,
                                             @Valid @RequestBody UpdateTaskRequest req) {
        return ApiResponse.ok(taskService.update(id, req));
    }

    @DeleteMapping("/api/v1/tasks/{id}")
    @PreAuthorize("@accessGuard.canAccessTask(#id)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/api/v1/tasks/{id}/move")
    @PreAuthorize("@accessGuard.canAccessTask(#id)")
    public ApiResponse<TaskResponse> move(@PathVariable Long id,
                                           @Valid @RequestBody MoveTaskRequest req) {
        return ApiResponse.ok(taskMoveService.move(id, req, SecurityUtils.currentUserId()));
    }

    @PostMapping("/api/v1/tasks/{id}/assignees")
    @PreAuthorize("@accessGuard.canAccessTask(#id)")
    public ApiResponse<TaskResponse> addAssignee(@PathVariable Long id,
                                                  @Valid @RequestBody AssigneeRequest req) {
        return ApiResponse.ok(taskService.addAssignee(id, req.userId(), SecurityUtils.currentUserId()));
    }

    @DeleteMapping("/api/v1/tasks/{id}/assignees/{userId}")
    @PreAuthorize("@accessGuard.canAccessTask(#id)")
    public ApiResponse<TaskResponse> removeAssignee(@PathVariable Long id,
                                                     @PathVariable Long userId) {
        return ApiResponse.ok(taskService.removeAssignee(id, userId));
    }
}
