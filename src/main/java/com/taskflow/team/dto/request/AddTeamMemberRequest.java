package com.taskflow.team.dto.request;

import com.taskflow.team.enums.TeamMemberRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddTeamMemberRequest(
        @NotNull @Positive Long userId,
        @NotNull TeamMemberRole role
) {
}
