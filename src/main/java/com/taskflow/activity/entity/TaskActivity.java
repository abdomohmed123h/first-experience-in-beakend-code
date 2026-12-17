package com.taskflow.activity.entity;

import com.taskflow.activity.enums.ActivityType;
import com.taskflow.common.persistence.CreatedAtEntity;
import com.taskflow.task.entity.Task;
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

import java.util.Objects;

@Entity
@Table(name = "task_activities")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaskActivity extends CreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id")
    private User actorUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false, length = 30)
    private ActivityType activityType;

    @Column(nullable = false, length = 500)
    private String description;

    public TaskActivity(Task task, User actorUser, ActivityType activityType, String description) {
        this.task = Objects.requireNonNull(task, "task must not be null");
        this.actorUser = actorUser;
        this.activityType = Objects.requireNonNull(activityType, "activityType must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
    }
}
