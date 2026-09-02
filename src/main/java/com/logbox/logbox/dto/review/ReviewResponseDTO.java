package com.logbox.logbox.dto.review;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReviewResponseDTO(
        Long id,
        Long userId,
        String username,
        Long gameId,
        String gameTitle,
        Integer rating,
        LocalDate dateFinished,
        String reviewText,
        LocalDateTime createdAt
) {}
