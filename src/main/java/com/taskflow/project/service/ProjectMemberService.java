package com.taskflow.project.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.project.dto.request.AddProjectMemberRequest;
import com.taskflow.project.dto.request.ChangeProjectMemberRoleRequest;
import com.taskflow.project.dto.response.ProjectMemberResponse;
import org.springframework.data.domain.Pageable;

public interface ProjectMemberService {

    PageResponse<ProjectMemberResponse> listMembers(Long projectId, Pageable pageable, Long actingUserId);

    ProjectMemberResponse addMember(Long projectId, AddProjectMemberRequest request, Long actingUserId);

    ProjectMemberResponse changeMemberRole(
            Long projectId,
            Long userId,
            ChangeProjectMemberRoleRequest request,
            Long actingUserId
    );

    void removeMember(Long projectId, Long userId, Long actingUserId);
}
