package com.example.todoserver.dto.post;

import com.example.todoserver.domain.entity.BoardPost;
import com.example.todoserver.dto.comment.CommentResponse;

import java.time.LocalDateTime;
import java.util.List;

public record PostDetailResponse(
        Long id,
        String title,
        String content,
        String writerName,
        long viewCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<CommentResponse> comments
) {
    public static PostDetailResponse from(BoardPost post) {
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getWriterName(),
                post.getViewCount(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getComments().stream().map(CommentResponse::from).toList()
        );
    }
}
