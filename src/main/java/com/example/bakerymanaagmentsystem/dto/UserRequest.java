package com.example.bakerymanaagmentsystem.dto;

public record UserRequest(
        String username,
        String role,
        String email,
        String password
) {
}
