package com.taskflow.project.dto.request;

import com.taskflow.common.validation.ScheduleFields;
import com.taskflow.common.validation.ValidSchedule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidSchedule
public record UpdateProjectRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 5000) String description,
        LocalDate plannedStartDate,
        LocalDate deadline,
        @NotNull Long version
) implements ScheduleFields {
}
