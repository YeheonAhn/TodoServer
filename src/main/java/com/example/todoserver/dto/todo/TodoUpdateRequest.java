package com.example.todoserver.dto.todo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TodoUpdateRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 1000) String content
) {
}
