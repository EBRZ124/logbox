package com.logbox.logbox.dto.review;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ReviewRequestDTO(
        @NotNull Long gameId,
        @NotNull @Min(1) @Max(10) Integer rating,
        @NotNull @PastOrPresent LocalDate dateFinished,
        @Size(max = 2000) String reviewText
) {}