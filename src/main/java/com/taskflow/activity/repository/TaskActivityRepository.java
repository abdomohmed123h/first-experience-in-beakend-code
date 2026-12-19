package com.taskflow.activity.repository;

import com.taskflow.activity.entity.TaskActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskActivityRepository extends JpaRepository<TaskActivity, Long> {

    @EntityGraph(attributePaths = "actorUser")
    Page<TaskActivity> findAllByTask_Id(Long taskId, Pageable pageable);
}
