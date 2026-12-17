package com.taskflow.task.entity;

import com.taskflow.common.persistence.CreatedAtEntity;
import com.taskflow.skill.entity.Skill;
import com.taskflow.skill.enums.ProficiencyLevel;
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
@Table(name = "task_required_skills")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TaskRequiredSkill extends CreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "minimum_proficiency", length = 30)
    private ProficiencyLevel minimumProficiency;

    public TaskRequiredSkill(Task task, Skill skill, ProficiencyLevel minimumProficiency) {
        this.task = Objects.requireNonNull(task, "task must not be null");
        this.skill = Objects.requireNonNull(skill, "skill must not be null");
        this.minimumProficiency = minimumProficiency;
    }

    public void changeMinimumProficiency(ProficiencyLevel minimumProficiency) {
        this.minimumProficiency = minimumProficiency;
    }
}
