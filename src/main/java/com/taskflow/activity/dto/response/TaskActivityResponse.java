package com.taskflow.activity.dto.response;

import com.taskflow.activity.enums.ActivityType;

import java.time.OffsetDateTime;

public record TaskActivityResponse(
        Long id,
        Long taskId,
        Long actorUserId,
        String actorUserDisplayName,
        ActivityType activityType,
        String description,
        OffsetDateTime createdAt
) {
}
