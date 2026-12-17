package com.taskflow.project.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.project.dto.request.ChangeProjectStatusRequest;
import com.taskflow.project.dto.request.CreateProjectRequest;
import com.taskflow.project.dto.request.UpdateProjectRequest;
import com.taskflow.project.dto.response.ProjectResponse;
import org.springframework.data.domain.Pageable;

public interface ProjectService {

    ProjectResponse createProject(CreateProjectRequest request, Long actingUserId);

    ProjectResponse getProject(Long projectId, Long actingUserId);

    PageResponse<ProjectResponse> listMyProjects(Pageable pageable, Long actingUserId);

    ProjectResponse updateProject(Long projectId, UpdateProjectRequest request, Long actingUserId);

    ProjectResponse changeProjectStatus(
            Long projectId,
            ChangeProjectStatusRequest request,
            Long actingUserId
    );
}
