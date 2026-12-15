package com.example.post_api_proj;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public record UpdatePostRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be 100 characters or fewer")
    String title,

    @NotBlank(message = "Content is required")
    String content
) {}
