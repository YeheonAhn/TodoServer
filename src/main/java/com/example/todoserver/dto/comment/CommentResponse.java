package com.example.todoserver.dto.comment;

import com.example.todoserver.domain.entity.Comment;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String content,
        String writerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getWriterName(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
