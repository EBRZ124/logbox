package com.logbox.logbox.dto.auth;

import com.logbox.logbox.entity.UserRole;

public record UserResponseDTO(
        Long id,
        String username,
        String email,
        UserRole role
) {}
