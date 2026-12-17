package com.taskflow.skill.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSkillRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 5000) String description,
        @NotNull Long version
) {
}
