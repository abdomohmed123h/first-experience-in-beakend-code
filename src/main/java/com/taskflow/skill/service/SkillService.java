package com.taskflow.skill.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.skill.dto.request.CreateSkillRequest;
import com.taskflow.skill.dto.request.SetUserSkillRequest;
import com.taskflow.skill.dto.request.UpdateSkillRequest;
import com.taskflow.skill.dto.response.SkillResponse;
import com.taskflow.skill.dto.response.UserSkillResponse;
import org.springframework.data.domain.Pageable;

public interface SkillService {

    SkillResponse createSkill(CreateSkillRequest request, Long actingUserId);

    SkillResponse updateSkill(Long skillId, UpdateSkillRequest request, Long actingUserId);

    SkillResponse getSkill(Long skillId, Long actingUserId);

    PageResponse<SkillResponse> listSkills(Pageable pageable, Long actingUserId);

    UserSkillResponse setUserSkill(
            Long userId,
            Long skillId,
            SetUserSkillRequest request,
            Long actingUserId
    );

    void removeUserSkill(Long userId, Long skillId, Long actingUserId);

    PageResponse<UserSkillResponse> listUserSkills(
            Long userId,
            Pageable pageable,
            Long actingUserId
    );
}
