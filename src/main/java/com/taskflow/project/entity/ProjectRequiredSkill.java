package com.taskflow.project.entity;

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
@Table(name = "project_required_skills")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProjectRequiredSkill extends CreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "required_count", nullable = false)
    private int requiredCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "minimum_proficiency", length = 30)
    private ProficiencyLevel minimumProficiency;

    public ProjectRequiredSkill(
            Project project,
            Skill skill,
            int requiredCount,
            ProficiencyLevel minimumProficiency
    ) {
        this.project = Objects.requireNonNull(project, "project must not be null");
        this.skill = Objects.requireNonNull(skill, "skill must not be null");
        validateRequiredCount(requiredCount);
        this.requiredCount = requiredCount;
        this.minimumProficiency = minimumProficiency;
    }

    public void changeRequiredCount(int requiredCount) {
        validateRequiredCount(requiredCount);
        this.requiredCount = requiredCount;
    }

    public void changeMinimumProficiency(ProficiencyLevel minimumProficiency) {
        this.minimumProficiency = minimumProficiency;
    }

    private static void validateRequiredCount(int requiredCount) {
        if (requiredCount < 1) {
            throw new IllegalArgumentException("requiredCount must be at least 1");
        }
    }
}
