package com.taskflow.comment.dto.response;

import java.time.OffsetDateTime;

public record CommentResponse(
        Long id,
        Long taskId,
        Long authorUserId,
        String authorDisplayName,
        String content,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long version
) {
}
