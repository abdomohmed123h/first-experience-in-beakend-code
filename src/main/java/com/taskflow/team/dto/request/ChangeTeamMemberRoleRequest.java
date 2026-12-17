package com.taskflow.team.dto.request;

import com.taskflow.team.enums.TeamMemberRole;
import jakarta.validation.constraints.NotNull;

public record ChangeTeamMemberRoleRequest(@NotNull TeamMemberRole role) {
}
