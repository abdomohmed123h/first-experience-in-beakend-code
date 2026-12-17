package com.taskflow.activity.service.impl;

import com.taskflow.activity.dto.response.TaskActivityResponse;
import com.taskflow.activity.mapper.TaskActivityMapper;
import com.taskflow.activity.repository.TaskActivityRepository;
import com.taskflow.activity.service.TaskActivityService;
import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.task.entity.Task;
import com.taskflow.task.repository.TaskRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskActivityServiceImpl implements TaskActivityService {

    private final TaskActivityRepository taskActivityRepository;
    private final TaskRepository taskRepository;
    private final TaskActivityMapper taskActivityMapper;
    private final AccessPolicy accessPolicy;

    public TaskActivityServiceImpl(
            TaskActivityRepository taskActivityRepository,
            TaskRepository taskRepository,
            TaskActivityMapper taskActivityMapper,
            AccessPolicy accessPolicy
    ) {
        this.taskActivityRepository = taskActivityRepository;
        this.taskRepository = taskRepository;
        this.taskActivityMapper = taskActivityMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PageResponse<TaskActivityResponse> listTaskActivity(
            Long taskId,
            Pageable pageable,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "task activity");
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: id=" + taskId));
        accessPolicy.requireProjectMember(
                actingUserId, task.getProject(), "read", "task activity"
        );
        return PageResponse.from(
                taskActivityRepository.findAllByTask_Id(taskId, pageable)
                        .map(taskActivityMapper::toResponse)
        );
    }
}
