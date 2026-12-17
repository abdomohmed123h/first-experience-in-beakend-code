package com.taskflow.comment.controller;

import com.taskflow.comment.dto.request.CreateCommentRequest;
import com.taskflow.comment.dto.request.EditCommentRequest;
import com.taskflow.comment.dto.response.CommentResponse;
import com.taskflow.comment.service.CommentService;
import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CommentController {

    private final CommentService commentService;
    private final AuthenticatedActorResolver actorResolver;

    public CommentController(
            CommentService commentService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.commentService = commentService;
        this.actorResolver = actorResolver;
    }

    @GetMapping("/api/tasks/{taskId}/comments")
    public PageResponse<CommentResponse> listComments(
            @PathVariable Long taskId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return commentService.listTaskComments(
                taskId, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @PostMapping("/api/tasks/{taskId}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long taskId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.addComment(
                        taskId, request, actorResolver.requireUserId(authentication)
                ));
    }

    @PutMapping("/api/comments/{commentId}")
    public CommentResponse editComment(
            @PathVariable Long commentId,
            @Valid @RequestBody EditCommentRequest request,
            Authentication authentication
    ) {
        return commentService.editComment(
                commentId, request, actorResolver.requireUserId(authentication)
        );
    }
}
