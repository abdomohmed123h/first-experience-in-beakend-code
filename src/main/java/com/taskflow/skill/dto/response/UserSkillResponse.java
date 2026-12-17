package com.taskflow.skill.dto.response;

import com.taskflow.skill.enums.ProficiencyLevel;

import java.time.OffsetDateTime;

public record UserSkillResponse(
        Long id,
        Long userId,
        Long skillId,
        String skillName,
        ProficiencyLevel proficiency,
        OffsetDateTime createdAt
) {
}
