package com.taskflow.task.dto.response;

import com.taskflow.task.enums.TaskPriority;
import com.taskflow.task.enums.TaskStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record TaskResponse(
        Long id,
        Long projectId,
        Long teamId,
        Long createdByUserId,
        Long assignedUserId,
        String assignedUserDisplayName,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate plannedStartDate,
        LocalDate deadline,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long version
) {
}
