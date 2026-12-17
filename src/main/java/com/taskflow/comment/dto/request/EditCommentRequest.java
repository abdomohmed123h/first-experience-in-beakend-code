package com.taskflow.comment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EditCommentRequest(
        @NotBlank @Size(max = 5000) String content,
        @NotNull Long version
) {
}
