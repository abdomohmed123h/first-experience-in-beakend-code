package com.taskflow.task.controller;

import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import com.taskflow.task.dto.request.AssignTaskRequest;
import com.taskflow.task.dto.request.ChangeTaskStatusRequest;
import com.taskflow.task.dto.request.CreateTaskRequest;
import com.taskflow.task.dto.request.SetTaskRequiredSkillRequest;
import com.taskflow.task.dto.request.UnassignTaskRequest;
import com.taskflow.task.dto.request.UpdateTaskRequest;
import com.taskflow.task.dto.response.TaskRequiredSkillResponse;
import com.taskflow.task.dto.response.TaskResponse;
import com.taskflow.task.enums.TaskStatus;
import com.taskflow.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskController {

    private final TaskService taskService;
    private final AuthenticatedActorResolver actorResolver;

    public TaskController(TaskService taskService, AuthenticatedActorResolver actorResolver) {
        this.taskService = taskService;
        this.actorResolver = actorResolver;
    }

    @PostMapping("/api/projects/{projectId}/teams/{teamId}/tasks")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long projectId,
            @PathVariable Long teamId,
            @Valid @RequestBody CreateTaskRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(
                        projectId,
                        teamId,
                        request,
                        actorResolver.requireUserId(authentication)
                ));
    }

    @GetMapping("/api/tasks/{taskId}")
    public TaskResponse getTask(@PathVariable Long taskId, Authentication authentication) {
        return taskService.getTask(taskId, actorResolver.requireUserId(authentication));
    }

    @GetMapping("/api/projects/{projectId}/tasks")
    public PageResponse<TaskResponse> listProjectTasks(
            @PathVariable Long projectId,
            @RequestParam TaskStatus status,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return taskService.listProjectTasks(
                projectId, status, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @GetMapping("/api/teams/{teamId}/tasks")
    public PageResponse<TaskResponse> listTeamTasks(
            @PathVariable Long teamId,
            @RequestParam TaskStatus status,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return taskService.listTeamTasks(
                teamId, status, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @GetMapping("/api/tasks/assigned-to-me")
    public PageResponse<TaskResponse> listAssignedTasks(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return taskService.listAssignedTasks(pageable, actorResolver.requireUserId(authentication));
    }

    @PutMapping("/api/tasks/{taskId}")
    public TaskResponse updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            Authentication authentication
    ) {
        return taskService.updateTask(
                taskId, request, actorResolver.requireUserId(authentication)
        );
    }

    @PatchMapping("/api/tasks/{taskId}/status")
    public TaskResponse changeStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody ChangeTaskStatusRequest request,
            Authentication authentication
    ) {
        return taskService.changeTaskStatus(
                taskId, request, actorResolver.requireUserId(authentication)
        );
    }

    @PutMapping("/api/tasks/{taskId}/assignee")
    public TaskResponse assignTask(
            @PathVariable Long taskId,
            @Valid @RequestBody AssignTaskRequest request,
            Authentication authentication
    ) {
        return taskService.assignTask(
                taskId, request, actorResolver.requireUserId(authentication)
        );
    }

    @PatchMapping("/api/tasks/{taskId}/unassign")
    public TaskResponse unassignTask(
            @PathVariable Long taskId,
            @Valid @RequestBody UnassignTaskRequest request,
            Authentication authentication
    ) {
        return taskService.unassignTask(
                taskId, request, actorResolver.requireUserId(authentication)
        );
    }

    @GetMapping("/api/tasks/{taskId}/required-skills")
    public PageResponse<TaskRequiredSkillResponse> listRequiredSkills(
            @PathVariable Long taskId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return taskService.listRequiredSkills(
                taskId, pageable, actorResolver.requireUserId(authentication)
        );
    }

    @PutMapping("/api/tasks/{taskId}/required-skills/{skillId}")
    public TaskRequiredSkillResponse setRequiredSkill(
            @PathVariable Long taskId,
            @PathVariable Long skillId,
            @Valid @RequestBody SetTaskRequiredSkillRequest request,
            Authentication authentication
    ) {
        return taskService.setRequiredSkill(
                taskId, skillId, request, actorResolver.requireUserId(authentication)
        );
    }

    @DeleteMapping("/api/tasks/{taskId}/required-skills/{skillId}")
    public ResponseEntity<Void> removeRequiredSkill(
            @PathVariable Long taskId,
            @PathVariable Long skillId,
            Authentication authentication
    ) {
        taskService.removeRequiredSkill(taskId, skillId, actorResolver.requireUserId(authentication));
        return ResponseEntity.noContent().build();
    }
}
