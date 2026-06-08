package com.example.taskman.activity;

import com.example.taskman.activity.dto.ActivityResponse;
import com.example.taskman.common.response.ApiResponse;
import com.example.taskman.common.response.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("isAuthenticated()")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/api/v1/workspaces/{workspaceId}/activity")
    @PreAuthorize("@accessGuard.isMember(#workspaceId)")
    public ResponseEntity<ApiResponse<PageResponse<ActivityResponse>>> workspaceActivity(
            @PathVariable Long workspaceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        return ResponseEntity.ok(ApiResponse.ok(activityService.listByWorkspace(workspaceId, page, size)));
    }

    @GetMapping("/api/v1/tasks/{taskId}/activity")
    @PreAuthorize("@accessGuard.canAccessTask(#taskId)")
    public ResponseEntity<ApiResponse<PageResponse<ActivityResponse>>> taskActivity(
            @PathVariable Long taskId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        return ResponseEntity.ok(ApiResponse.ok(activityService.listByTask(taskId, page, size)));
    }
}
