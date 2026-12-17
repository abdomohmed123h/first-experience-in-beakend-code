package com.taskflow.skill.dto.request;

import com.taskflow.skill.enums.ProficiencyLevel;
import jakarta.validation.constraints.NotNull;

public record SetUserSkillRequest(@NotNull ProficiencyLevel proficiency) {
}
