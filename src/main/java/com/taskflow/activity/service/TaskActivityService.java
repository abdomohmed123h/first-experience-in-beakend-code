package com.taskflow.activity.service;

import com.taskflow.activity.dto.response.TaskActivityResponse;
import com.taskflow.common.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface TaskActivityService {

    PageResponse<TaskActivityResponse> listTaskActivity(
            Long taskId,
            Pageable pageable,
            Long actingUserId
    );
}
