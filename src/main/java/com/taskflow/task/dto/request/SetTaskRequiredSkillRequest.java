package com.taskflow.task.dto.request;

import com.taskflow.skill.enums.ProficiencyLevel;

public record SetTaskRequiredSkillRequest(ProficiencyLevel minimumProficiency) {
}
