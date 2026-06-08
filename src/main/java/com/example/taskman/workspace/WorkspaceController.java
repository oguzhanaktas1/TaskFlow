package com.example.taskman.workspace;

import com.example.taskman.common.response.ApiResponse;
import com.example.taskman.common.security.SecurityUtils;
import com.example.taskman.workspace.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workspaces")
@RequiredArgsConstructor
@Tag(name = "Workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @GetMapping
    public ApiResponse<List<WorkspaceResponse>> list() {
        return ApiResponse.ok(workspaceService.findAllForUser(SecurityUtils.currentUserId()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkspaceResponse> create(@Valid @RequestBody CreateWorkspaceRequest req) {
        return ApiResponse.ok(workspaceService.create(req, SecurityUtils.currentUserId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessGuard.isMember(#id)")
    public ApiResponse<WorkspaceResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(workspaceService.findById(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("@accessGuard.isAdminOrOwner(#id)")
    public ApiResponse<WorkspaceResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateWorkspaceRequest req) {
        return ApiResponse.ok(workspaceService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@accessGuard.isOwner(#id)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workspaceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    @PreAuthorize("@accessGuard.isMember(#id)")
    public ApiResponse<List<WorkspaceMemberResponse>> getMembers(@PathVariable Long id) {
        return ApiResponse.ok(workspaceService.getMembers(id));
    }

    @PostMapping("/{id}/members")
    @PreAuthorize("@accessGuard.isAdminOrOwner(#id)")
    public ApiResponse<WorkspaceMemberResponse> addMember(@PathVariable Long id,
                                                           @Valid @RequestBody AddMemberRequest req) {
        return ApiResponse.ok(workspaceService.addMember(id, req, SecurityUtils.currentUserId()));
    }

    @PatchMapping("/{id}/members/{userId}")
    @PreAuthorize("@accessGuard.isOwner(#id)")
    public ApiResponse<WorkspaceMemberResponse> updateMemberRole(@PathVariable Long id,
                                                                   @PathVariable Long userId,
                                                                   @Valid @RequestBody UpdateMemberRoleRequest req) {
        return ApiResponse.ok(workspaceService.updateMemberRole(id, userId, req));
    }

    @DeleteMapping("/{id}/members/{userId}")
    @PreAuthorize("@accessGuard.isAdminOrOwner(#id) or #userId == authentication.principal.id")
    public ResponseEntity<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        workspaceService.removeMember(id, userId, SecurityUtils.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
