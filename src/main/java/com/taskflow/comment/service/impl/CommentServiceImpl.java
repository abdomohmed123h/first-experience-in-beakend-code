package com.taskflow.comment.service.impl;

import com.taskflow.activity.entity.TaskActivity;
import com.taskflow.activity.enums.ActivityType;
import com.taskflow.activity.repository.TaskActivityRepository;
import com.taskflow.authorization.AccessPolicy;
import com.taskflow.comment.dto.request.CreateCommentRequest;
import com.taskflow.comment.dto.request.EditCommentRequest;
import com.taskflow.comment.dto.response.CommentResponse;
import com.taskflow.comment.entity.Comment;
import com.taskflow.comment.mapper.CommentMapper;
import com.taskflow.comment.repository.CommentRepository;
import com.taskflow.comment.service.CommentService;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.common.util.VersionChecker;
import com.taskflow.task.entity.Task;
import com.taskflow.task.repository.TaskRepository;
import com.taskflow.user.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final TaskActivityRepository taskActivityRepository;
    private final CommentMapper commentMapper;
    private final AccessPolicy accessPolicy;

    public CommentServiceImpl(
            CommentRepository commentRepository,
            TaskRepository taskRepository,
            TaskActivityRepository taskActivityRepository,
            CommentMapper commentMapper,
            AccessPolicy accessPolicy
    ) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.taskActivityRepository = taskActivityRepository;
        this.commentMapper = commentMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PageResponse<CommentResponse> listTaskComments(
            Long taskId,
            Pageable pageable,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "task comments");
        Task task = findTask(taskId);
        accessPolicy.requireProjectMember(actingUserId, task.getProject(), "read", "task comments");
        return PageResponse.from(
                commentRepository.findAllByTask_Id(taskId, pageable)
                        .map(commentMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public CommentResponse addComment(
            Long taskId,
            CreateCommentRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "add comment to", "task");
        Task task = findTask(taskId);
        accessPolicy.requireProjectContributor(
                actingUserId, task.getProject(), "add comment to", "task"
        );
        accessPolicy.requireProjectNotTerminal(task.getProject(), "add comment");
        User actor = accessPolicy.requireEnabledActor(actingUserId, "add comment to", "task");

        Comment comment = commentRepository.saveAndFlush(new Comment(task, actor, request.content()));
        taskActivityRepository.saveAndFlush(
                new TaskActivity(task, actor, ActivityType.COMMENT_ADDED, "Comment added.")
        );
        return commentMapper.toResponse(comment);
    }

    @Override
    @Transactional
    public CommentResponse editComment(
            Long commentId,
            EditCommentRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "edit", "comment");
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comment not found: id=" + commentId
                ));
        Task task = comment.getTask();
        accessPolicy.requireProjectContributor(
                actingUserId, task.getProject(), "edit comment on", "task"
        );
        accessPolicy.requireSelf(
                actingUserId, comment.getAuthor().getId(), "edit", "comment"
        );
        accessPolicy.requireProjectNotTerminal(task.getProject(), "edit comment");
        VersionChecker.check(Comment.class, commentId, request.version(), comment.getVersion());

        comment.edit(request.content());
        return commentMapper.toResponse(commentRepository.saveAndFlush(comment));
    }

    private Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: id=" + taskId));
    }
}
