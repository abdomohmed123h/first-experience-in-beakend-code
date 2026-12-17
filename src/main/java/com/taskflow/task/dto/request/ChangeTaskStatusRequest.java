package com.taskflow.task.dto.request;

import com.taskflow.task.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeTaskStatusRequest(@NotNull TaskStatus status, @NotNull Long version) {
}
