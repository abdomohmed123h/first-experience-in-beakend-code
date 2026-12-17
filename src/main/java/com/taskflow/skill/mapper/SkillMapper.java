package com.taskflow.skill.mapper;

import com.taskflow.skill.dto.response.SkillResponse;
import com.taskflow.skill.entity.Skill;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SkillMapper {

    SkillResponse toResponse(Skill skill);
}
