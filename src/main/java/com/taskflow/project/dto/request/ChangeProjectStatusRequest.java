package com.taskflow.project.dto.request;

import com.taskflow.project.enums.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeProjectStatusRequest(@NotNull ProjectStatus status, @NotNull Long version) {
}
