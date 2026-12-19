package com.taskflow.comment.repository;

import com.taskflow.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = "author")
    Page<Comment> findAllByTask_Id(Long taskId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"author", "task", "task.project"})
    Optional<Comment> findById(Long id);
}
