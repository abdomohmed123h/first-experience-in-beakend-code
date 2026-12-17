package com.taskflow.task.mapper;

import com.taskflow.task.dto.response.TaskRequiredSkillResponse;
import com.taskflow.task.entity.TaskRequiredSkill;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping skillName needs the linked skill to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TaskRequiredSkillMapper {

    @Mapping(target = "taskId", source = "task.id")
    @Mapping(target = "skillId", source = "skill.id")
    @Mapping(target = "skillName", source = "skill.name")
    TaskRequiredSkillResponse toResponse(TaskRequiredSkill requiredSkill);
}
