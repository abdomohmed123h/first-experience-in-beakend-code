package com.taskflow.project.entity;

import com.taskflow.common.persistence.AuditedEntity;
import com.taskflow.project.enums.ProjectStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "projects")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectStatus status;

    @Column(name = "planned_start_date")
    private LocalDate plannedStartDate;

    @Column(name = "deadline")
    private LocalDate deadline;

    public Project(
            String name,
            String description,
            ProjectStatus status,
            LocalDate plannedStartDate,
            LocalDate deadline
    ) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = description;
        this.status = Objects.requireNonNull(status, "status must not be null");
        validateSchedule(plannedStartDate, deadline);
        this.plannedStartDate = plannedStartDate;
        this.deadline = deadline;
    }

    public void rename(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public void changeStatus(ProjectStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public void reschedule(LocalDate plannedStartDate, LocalDate deadline) {
        validateSchedule(plannedStartDate, deadline);
        this.plannedStartDate = plannedStartDate;
        this.deadline = deadline;
    }

    private static void validateSchedule(LocalDate plannedStartDate, LocalDate deadline) {
        if (plannedStartDate != null && deadline != null && deadline.isBefore(plannedStartDate)) {
            throw new IllegalArgumentException("deadline must not be before plannedStartDate");
        }
    }
}
