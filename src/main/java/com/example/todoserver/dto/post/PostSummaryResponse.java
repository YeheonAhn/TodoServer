package com.example.todoserver.dto.post;

import com.example.todoserver.domain.entity.BoardPost;

import java.time.LocalDateTime;

public record PostSummaryResponse(
        Long id,
        String title,
        String writerName,
        long viewCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PostSummaryResponse from(BoardPost post) {
        return new PostSummaryResponse(
                post.getId(),
                post.getTitle(),
                post.getWriterName(),
                post.getViewCount(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
