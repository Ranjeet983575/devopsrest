package com.example.awsdemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
        @NotBlank @Size(max = 120) String title,
        @Size(max = 1000) String description,
        boolean completed,
        @Size(max = 2048) String imageUrl) {
}
