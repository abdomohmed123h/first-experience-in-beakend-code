package com.taskflow.task.dto.response;

import com.taskflow.skill.enums.ProficiencyLevel;

import java.time.OffsetDateTime;

public record TaskRequiredSkillResponse(
        Long id,
        Long taskId,
        Long skillId,
        String skillName,
        ProficiencyLevel minimumProficiency,
        OffsetDateTime createdAt
) {
}
