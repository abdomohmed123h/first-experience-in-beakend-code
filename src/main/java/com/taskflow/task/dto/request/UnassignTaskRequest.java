package com.taskflow.task.dto.request;

import jakarta.validation.constraints.NotNull;

public record UnassignTaskRequest(@NotNull Long version) {
}
