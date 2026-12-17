package com.taskflow.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ScheduleValidator implements ConstraintValidator<ValidSchedule, ScheduleFields> {

    @Override
    public boolean isValid(ScheduleFields value, ConstraintValidatorContext context) {
        if (value == null || value.plannedStartDate() == null || value.deadline() == null) {
            return true;
        }
        return !value.deadline().isBefore(value.plannedStartDate());
    }
}
