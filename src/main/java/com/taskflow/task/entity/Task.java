package com.taskflow.task.entity;

import com.taskflow.common.persistence.AuditedEntity;
import com.taskflow.project.entity.Project;
import com.taskflow.team.entity.Team;
import com.taskflow.task.enums.TaskPriority;
import com.taskflow.task.enums.TaskStatus;
import com.taskflow.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "tasks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Task extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskPriority priority;

    @Column(name = "planned_start_date")
    private LocalDate plannedStartDate;

    @Column(name = "deadline")
    private LocalDate deadline;

    public Task(Project project, Team team, User createdBy, String title, TaskPriority priority) {
        this.team = Objects.requireNonNull(team, "team must not be null");
        Project teamProject = Objects.requireNonNull(team.getProject(), "team project must not be null");
        if (!sameProject(Objects.requireNonNull(project, "project must not be null"), teamProject)) {
            throw new IllegalArgumentException("team must belong to the supplied project");
        }
        this.project = teamProject;
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
        this.status = TaskStatus.TODO;
    }

    public void rename(String title) {
        this.title = Objects.requireNonNull(title, "title must not be null");
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public void assignTo(User user) {
        assignedUser = Objects.requireNonNull(user, "user must not be null");
    }

    public void unassign() {
        assignedUser = null;
    }

    public void changeStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public void reschedule(LocalDate plannedStartDate, LocalDate deadline) {
        validateSchedule(plannedStartDate, deadline);
        this.plannedStartDate = plannedStartDate;
        this.deadline = deadline;
    }

    public void changePriority(TaskPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
    }

    private static boolean sameProject(Project first, Project second) {
        if (first == second) {
            return true;
        }
        Long firstId = first.getId();
        Long secondId = second.getId();
        return firstId != null && firstId.equals(secondId);
    }

    private static void validateSchedule(LocalDate plannedStartDate, LocalDate deadline) {
        if (plannedStartDate != null && deadline != null && deadline.isBefore(plannedStartDate)) {
            throw new IllegalArgumentException("deadline must not be before plannedStartDate");
        }
    }
}
