package com.logbox.logbox.dto.auth;

public record UserResponseDTO(
        Long id,
        String username,
        String email
) {}
