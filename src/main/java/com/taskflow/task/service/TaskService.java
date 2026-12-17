package com.taskflow.task.service;

import com.taskflow.common.response.PageResponse;
import com.taskflow.skill.enums.ProficiencyLevel;
import com.taskflow.task.dto.request.AssignTaskRequest;
import com.taskflow.task.dto.request.ChangeTaskStatusRequest;
import com.taskflow.task.dto.request.CreateTaskRequest;
import com.taskflow.task.dto.request.SetTaskRequiredSkillRequest;
import com.taskflow.task.dto.request.UnassignTaskRequest;
import com.taskflow.task.dto.request.UpdateTaskRequest;
import com.taskflow.task.dto.response.TaskRequiredSkillResponse;
import com.taskflow.task.dto.response.TaskResponse;
import com.taskflow.task.enums.TaskStatus;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    TaskResponse createTask(
            Long projectId,
            Long teamId,
            CreateTaskRequest request,
            Long actingUserId
    );

    TaskResponse getTask(Long taskId, Long actingUserId);

    PageResponse<TaskResponse> listProjectTasks(
            Long projectId,
            TaskStatus status,
            Pageable pageable,
            Long actingUserId
    );

    PageResponse<TaskResponse> listTeamTasks(
            Long teamId,
            TaskStatus status,
            Pageable pageable,
            Long actingUserId
    );

    PageResponse<TaskResponse> listAssignedTasks(Pageable pageable, Long actingUserId);

    TaskResponse updateTask(Long taskId, UpdateTaskRequest request, Long actingUserId);

    TaskResponse changeTaskStatus(
            Long taskId,
            ChangeTaskStatusRequest request,
            Long actingUserId
    );

    TaskResponse assignTask(Long taskId, AssignTaskRequest request, Long actingUserId);

    TaskResponse unassignTask(Long taskId, UnassignTaskRequest request, Long actingUserId);

    PageResponse<TaskRequiredSkillResponse> listRequiredSkills(
            Long taskId,
            Pageable pageable,
            Long actingUserId
    );

    TaskRequiredSkillResponse setRequiredSkill(
            Long taskId,
            Long skillId,
            SetTaskRequiredSkillRequest request,
            Long actingUserId
    );

    void removeRequiredSkill(Long taskId, Long skillId, Long actingUserId);
}
