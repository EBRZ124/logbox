package com.logbox.logbox.dto.auth;

public record LoginResponseDTO(
        String token,
        String username
) {}
