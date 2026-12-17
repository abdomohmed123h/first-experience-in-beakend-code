package com.taskflow.task.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignTaskRequest(
        @NotNull @Positive Long userId,
        @NotNull Long version
) {
}
