package com.example.todoserver.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostCreateRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 5000) String content
) {
}
