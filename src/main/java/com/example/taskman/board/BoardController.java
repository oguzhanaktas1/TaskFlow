package com.example.taskman.board;

import com.example.taskman.board.dto.*;
import com.example.taskman.common.response.ApiResponse;
import com.example.taskman.common.security.SecurityUtils;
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
@Tag(name = "Boards")
public class BoardController {

    private final BoardService boardService;

    // ── Board endpoints ────────────────────────────────────────────────────

    @GetMapping("/api/v1/workspaces/{wsId}/boards")
    @PreAuthorize("@accessGuard.isMember(#wsId)")
    public ApiResponse<List<BoardSummaryResponse>> list(@PathVariable Long wsId) {
        return ApiResponse.ok(boardService.findByWorkspace(wsId));
    }

    @PostMapping("/api/v1/workspaces/{wsId}/boards")
    @PreAuthorize("@accessGuard.isAdminOrOwner(#wsId)")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BoardSummaryResponse> create(@PathVariable Long wsId,
                                                     @Valid @RequestBody CreateBoardRequest req) {
        return ApiResponse.ok(boardService.create(wsId, req));
    }

    @GetMapping("/api/v1/boards/{id}")
    @PreAuthorize("@accessGuard.canAccessBoard(#id)")
    public ApiResponse<BoardDetailResponse> getDetail(@PathVariable Long id) {
        return ApiResponse.ok(boardService.getBoardDetail(id));
    }

    @PatchMapping("/api/v1/boards/{id}")
    @PreAuthorize("@accessGuard.isAdminOrOwnerForBoard(#id)")
    public ApiResponse<BoardSummaryResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateBoardRequest req) {
        return ApiResponse.ok(boardService.update(id, req));
    }

    @DeleteMapping("/api/v1/boards/{id}")
    @PreAuthorize("@accessGuard.isAdminOrOwnerForBoard(#id)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boardService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ── Column endpoints ───────────────────────────────────────────────────

    @PostMapping("/api/v1/boards/{id}/columns")
    @PreAuthorize("@accessGuard.isAdminOrOwnerForBoard(#id)")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ColumnResponse> createColumn(@PathVariable Long id,
                                                     @Valid @RequestBody CreateColumnRequest req) {
        return ApiResponse.ok(boardService.createColumn(id, req));
    }

    @PatchMapping("/api/v1/columns/{columnId}")
    @PreAuthorize("@accessGuard.isAdminOrOwnerForColumn(#columnId)")
    public ApiResponse<ColumnResponse> updateColumn(@PathVariable Long columnId,
                                                     @Valid @RequestBody UpdateColumnRequest req) {
        return ApiResponse.ok(boardService.updateColumn(columnId, req));
    }

    @DeleteMapping("/api/v1/columns/{columnId}")
    @PreAuthorize("@accessGuard.isAdminOrOwnerForColumn(#columnId)")
    public ResponseEntity<Void> deleteColumn(@PathVariable Long columnId) {
        boardService.deleteColumn(columnId);
        return ResponseEntity.noContent().build();
    }
}
