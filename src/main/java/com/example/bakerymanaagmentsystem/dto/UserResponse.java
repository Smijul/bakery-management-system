package com.example.bakerymanaagmentsystem.dto;

public record UserResponse(
        Long id,
        String username,
        String role,
        String email
) {
}
