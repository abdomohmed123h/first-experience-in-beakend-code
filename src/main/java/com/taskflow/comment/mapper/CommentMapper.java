package com.taskflow.comment.mapper;

import com.taskflow.comment.dto.response.CommentResponse;
import com.taskflow.comment.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Mapping authorDisplayName needs the linked author to be loaded before mapping.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CommentMapper {

    @Mapping(target = "taskId", source = "task.id")
    @Mapping(target = "authorUserId", source = "author.id")
    @Mapping(target = "authorDisplayName", source = "author.displayName")
    CommentResponse toResponse(Comment comment);
}
