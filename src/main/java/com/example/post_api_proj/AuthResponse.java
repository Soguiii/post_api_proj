package com.example.post_api_proj;

public record AuthResponse(
    Integer id,
    String username,
    String email,
    String message
) {}