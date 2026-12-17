package com.taskflow.comment.service;

import com.taskflow.comment.dto.request.CreateCommentRequest;
import com.taskflow.comment.dto.request.EditCommentRequest;
import com.taskflow.comment.dto.response.CommentResponse;
import com.taskflow.common.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface CommentService {

    PageResponse<CommentResponse> listTaskComments(
            Long taskId,
            Pageable pageable,
            Long actingUserId
    );

    CommentResponse addComment(
            Long taskId,
            CreateCommentRequest request,
            Long actingUserId
    );

    CommentResponse editComment(
            Long commentId,
            EditCommentRequest request,
            Long actingUserId
    );
}
