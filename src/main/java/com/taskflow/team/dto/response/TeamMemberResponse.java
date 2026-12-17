package com.taskflow.team.dto.response;

import com.taskflow.team.enums.TeamMemberRole;

import java.time.OffsetDateTime;

public record TeamMemberResponse(
        Long id,
        Long teamId,
        Long userId,
        String userDisplayName,
        TeamMemberRole role,
        OffsetDateTime createdAt
) {
}
