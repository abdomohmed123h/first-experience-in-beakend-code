package com.taskflow.project.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.project.dto.request.SetProjectRequiredSkillRequest;
import com.taskflow.project.dto.response.ProjectRequiredSkillResponse;
import org.springframework.data.domain.Pageable;

public interface ProjectRequiredSkillService {

    PageResponse<ProjectRequiredSkillResponse> listRequiredSkills(
            Long projectId,
            Pageable pageable,
            Long actingUserId
    );

    ProjectRequiredSkillResponse setRequiredSkill(
            Long projectId,
            Long skillId,
            SetProjectRequiredSkillRequest request,
            Long actingUserId
    );

    void removeRequiredSkill(Long projectId, Long skillId, Long actingUserId);
}
