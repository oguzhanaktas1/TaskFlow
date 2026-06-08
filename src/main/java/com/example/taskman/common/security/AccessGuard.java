package com.example.taskman.common.security;

import com.example.taskman.attachment.AttachmentRepository;
import com.example.taskman.board.BoardColumnRepository;
import com.example.taskman.board.BoardRepository;
import com.example.taskman.task.TaskRepository;
import com.example.taskman.workspace.WorkspaceMemberRepository;
import com.example.taskman.workspace.WorkspaceRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

/**
 * @PreAuthorize("@accessGuard.xxx(#param)") ifadelerinde kullanılan merkezi yetki bean'i.
 */
@Component("accessGuard")
@RequiredArgsConstructor
public class AccessGuard {

    private final WorkspaceMemberRepository memberRepository;
    private final BoardRepository boardRepository;
    private final BoardColumnRepository columnRepository;
    private final TaskRepository taskRepository;
    private final AttachmentRepository attachmentRepository;

    // ── Workspace ──────────────────────────────────────────────────────────

    public boolean isMember(Long workspaceId) {
        return memberRepository.existsByWorkspaceIdAndUserId(workspaceId, currentUserId());
    }

    public boolean isAdminOrOwner(Long workspaceId) {
        return memberRepository.findByWorkspaceIdAndUserId(workspaceId, currentUserId())
                .map(m -> m.getRole() == WorkspaceRole.OWNER || m.getRole() == WorkspaceRole.ADMIN)
                .orElse(false);
    }

    public boolean isOwner(Long workspaceId) {
        return memberRepository.findByWorkspaceIdAndUserId(workspaceId, currentUserId())
                .map(m -> m.getRole() == WorkspaceRole.OWNER)
                .orElse(false);
    }

    public WorkspaceRole roleIn(Long workspaceId) {
        return memberRepository.findByWorkspaceIdAndUserId(workspaceId, currentUserId())
                .map(m -> m.getRole())
                .orElseThrow(() -> new AccessDeniedException("Not a member"));
    }

    // ── Board ──────────────────────────────────────────────────────────────

    public boolean canAccessBoard(Long boardId) {
        return boardRepository.findByIdWithWorkspace(boardId)
                .map(b -> isMember(b.getWorkspace().getId()))
                .orElse(false);
    }

    public boolean isAdminOrOwnerForBoard(Long boardId) {
        return boardRepository.findByIdWithWorkspace(boardId)
                .map(b -> isAdminOrOwner(b.getWorkspace().getId()))
                .orElse(false);
    }

    // ── Column ─────────────────────────────────────────────────────────────

    public boolean canAccessColumn(Long columnId) {
        return columnRepository.findByIdWithBoard(columnId)
                .map(c -> isMember(c.getBoard().getWorkspace().getId()))
                .orElse(false);
    }

    public boolean isAdminOrOwnerForColumn(Long columnId) {
        return columnRepository.findByIdWithBoard(columnId)
                .map(c -> isAdminOrOwner(c.getBoard().getWorkspace().getId()))
                .orElse(false);
    }

    // ── Task ───────────────────────────────────────────────────────────────

    public boolean canAccessTask(Long taskId) {
        return taskRepository.findByIdWithDetails(taskId)
                .map(t -> isMember(t.getBoard().getWorkspace().getId()))
                .orElse(false);
    }

    // ── Attachment ─────────────────────────────────────────────────────────

    public boolean canAccessAttachment(Long attachmentId) {
        return attachmentRepository.findByIdWithTask(attachmentId)
                .map(a -> isMember(a.getTask().getBoard().getWorkspace().getId()))
                .orElse(false);
    }

    // ── Helper ─────────────────────────────────────────────────────────────

    private Long currentUserId() {
        return SecurityUtils.currentUserId();
    }
}
