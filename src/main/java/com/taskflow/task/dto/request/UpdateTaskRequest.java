package com.taskflow.task.dto.request;

import com.taskflow.common.validation.ScheduleFields;
import com.taskflow.common.validation.ValidSchedule;
import com.taskflow.task.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidSchedule
public record UpdateTaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String description,
        @NotNull TaskPriority priority,
        LocalDate plannedStartDate,
        LocalDate deadline,
        @NotNull Long version
) implements ScheduleFields {
}
