package com.taskflow.team.dto.response;

import com.taskflow.team.enums.TeamStatus;

import java.time.OffsetDateTime;

public record TeamResponse(
        Long id,
        Long projectId,
        String name,
        TeamStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long version
) {
}
