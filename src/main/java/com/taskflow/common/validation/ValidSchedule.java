package com.taskflow.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Invalid schedules result in HTTP 400 when request validation is enabled.
@Documented
@Constraint(validatedBy = ScheduleValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSchedule {

    String message() default "deadline must not be before plannedStartDate";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
