package com.taskflow.activity.controller;

import com.taskflow.activity.dto.response.TaskActivityResponse;
import com.taskflow.activity.service.TaskActivityService;
import com.taskflow.common.response.PageResponse;
import com.taskflow.config.AuthenticatedActorResolver;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks/{taskId}/activity")
public class TaskActivityController {

    private final TaskActivityService taskActivityService;
    private final AuthenticatedActorResolver actorResolver;

    public TaskActivityController(
            TaskActivityService taskActivityService,
            AuthenticatedActorResolver actorResolver
    ) {
        this.taskActivityService = taskActivityService;
        this.actorResolver = actorResolver;
    }

    @GetMapping
    public PageResponse<TaskActivityResponse> listActivity(
            @PathVariable Long taskId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}) Pageable pageable,
            Authentication authentication
    ) {
        return taskActivityService.listTaskActivity(
                taskId, pageable, actorResolver.requireUserId(authentication)
        );
    }
}
