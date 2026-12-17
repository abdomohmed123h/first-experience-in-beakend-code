package com.taskflow.project.mapper;

import com.taskflow.project.dto.response.ProjectRequiredSkillResponse;
import com.taskflow.project.entity.ProjectRequiredSkill;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping skillName needs the linked skill to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProjectRequiredSkillMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "skillId", source = "skill.id")
    @Mapping(target = "skillName", source = "skill.name")
    ProjectRequiredSkillResponse toResponse(ProjectRequiredSkill requiredSkill);
}
