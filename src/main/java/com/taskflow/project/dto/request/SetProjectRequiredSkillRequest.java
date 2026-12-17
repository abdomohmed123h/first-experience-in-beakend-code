package com.taskflow.project.dto.request;

import com.taskflow.skill.enums.ProficiencyLevel;
import jakarta.validation.constraints.Positive;

public record SetProjectRequiredSkillRequest(
        @Positive int requiredCount,
        ProficiencyLevel minimumProficiency
) {
}
