package com.taskflow.skill.mapper;

import com.taskflow.skill.dto.response.UserSkillResponse;
import com.taskflow.skill.entity.UserSkill;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping skillName needs the linked skill to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserSkillMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "skillId", source = "skill.id")
    @Mapping(target = "skillName", source = "skill.name")
    UserSkillResponse toResponse(UserSkill userSkill);
}
