package com.example.todoserver.dto.post;

public record PostViewStatsResponse(
        Long postId,
        long databaseViewCount,
        int inMemoryHitCount
) {
}
