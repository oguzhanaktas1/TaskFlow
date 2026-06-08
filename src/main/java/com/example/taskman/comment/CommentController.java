package com.example.taskman.comment;

import com.example.taskman.comment.dto.CommentResponse;
import com.example.taskman.comment.dto.CreateCommentRequest;
import com.example.taskman.comment.dto.UpdateCommentRequest;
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
@Tag(name = "Comments")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/api/v1/tasks/{taskId}/comments")
    @PreAuthorize("@accessGuard.canAccessTask(#taskId)")
    public ApiResponse<List<CommentResponse>> list(@PathVariable Long taskId) {
        return ApiResponse.ok(commentService.findByTask(taskId));
    }

    @PostMapping("/api/v1/tasks/{taskId}/comments")
    @PreAuthorize("@accessGuard.canAccessTask(#taskId)")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CommentResponse> create(@PathVariable Long taskId,
                                                @Valid @RequestBody CreateCommentRequest req) {
        return ApiResponse.ok(commentService.create(taskId, req, SecurityUtils.currentUserId()));
    }

    /** Sadece yazar düzenleyebilir — yetki servis katmanında kontrol edilir. */
    @PatchMapping("/api/v1/comments/{id}")
    public ApiResponse<CommentResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdateCommentRequest req) {
        return ApiResponse.ok(commentService.update(id, req, SecurityUtils.currentUserId()));
    }

    /** Sadece yazar silebilir — yetki servis katmanında kontrol edilir. */
    @DeleteMapping("/api/v1/comments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commentService.delete(id, SecurityUtils.currentUserId());
        return ResponseEntity.noContent().build();
    }
}
