package com.example.todoserver.dto.auth;

import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;

public record AuthUserResponse(
        Long id,
        String email,
        String nickname,
        UserRole role
) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(user.getId(), user.getEmail(), user.getNickname(), user.getRole());
    }
}
