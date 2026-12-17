package com.taskflow.project.dto.request;

import com.taskflow.project.enums.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

public record ChangeProjectMemberRoleRequest(@NotNull ProjectMemberRole role) {
}
