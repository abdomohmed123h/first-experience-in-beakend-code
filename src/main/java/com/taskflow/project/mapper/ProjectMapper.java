package com.taskflow.project.mapper;

import com.taskflow.project.dto.response.ProjectResponse;
import com.taskflow.project.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProjectMapper {

    ProjectResponse toResponse(Project project);
}
