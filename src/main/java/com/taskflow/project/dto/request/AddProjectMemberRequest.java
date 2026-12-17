package com.taskflow.project.dto.request;

import com.taskflow.project.enums.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddProjectMemberRequest(
        @NotNull @Positive Long userId,
        @NotNull ProjectMemberRole role
) {
}
