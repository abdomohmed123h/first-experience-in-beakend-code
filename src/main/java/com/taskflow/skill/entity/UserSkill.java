package com.taskflow.skill.entity;

import com.taskflow.common.persistence.CreatedAtEntity;
import com.taskflow.skill.enums.ProficiencyLevel;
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
@Table(name = "user_skills")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserSkill extends CreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProficiencyLevel proficiency;

    public UserSkill(User user, Skill skill, ProficiencyLevel proficiency) {
        this.user = Objects.requireNonNull(user, "user must not be null");
        this.skill = Objects.requireNonNull(skill, "skill must not be null");
        this.proficiency = Objects.requireNonNull(proficiency, "proficiency must not be null");
    }

    public void changeProficiency(ProficiencyLevel proficiency) {
        this.proficiency = Objects.requireNonNull(proficiency, "proficiency must not be null");
    }
}
