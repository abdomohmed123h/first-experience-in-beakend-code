package com.taskflow.project.dto.response;

import com.taskflow.skill.enums.ProficiencyLevel;

import java.time.OffsetDateTime;

public record ProjectRequiredSkillResponse(
        Long id,
        Long projectId,
        Long skillId,
        String skillName,
        int requiredCount,
        ProficiencyLevel minimumProficiency,
        OffsetDateTime createdAt
) {
}
