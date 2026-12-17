package com.taskflow.common.validation;

import java.time.LocalDate;

public interface ScheduleFields {

    LocalDate plannedStartDate();

    LocalDate deadline();
}
