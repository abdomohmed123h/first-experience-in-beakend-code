package com.taskflow.skill.dto.response;

import java.time.OffsetDateTime;

public record SkillResponse(
        Long id,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Long version
) {
}
