package com.taskflow.project.dto.response;

import com.taskflow.project.enums.ProjectMemberRole;

import java.time.OffsetDateTime;

public record ProjectMemberResponse(
        Long id,
        Long projectId,
        Long userId,
        String userDisplayName,
        ProjectMemberRole role,
        OffsetDateTime createdAt
) {
}
