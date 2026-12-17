package com.taskflow.project.dto.response;

import com.taskflow.project.enums.ProjectStatus;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        ProjectStatus status,
        LocalDate plannedStartDate,
        LocalDate deadline,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long version
) {
}
