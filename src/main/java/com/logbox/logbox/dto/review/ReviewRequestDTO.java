package com.logbox.logbox.dto.review;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ReviewRequestDTO(
        @NotNull Long gameId,
        @NotNull(message = "Choose a rating.")
        @Min(value = 1, message = "Choose a rating.")
        @Max(value = 10, message = "Choose a rating.")
        Integer rating,
        @NotNull(message = "Pick the date you finished the game.")
        @PastOrPresent(message = "The date can't be in the future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dateFinished,
        @Size(max = 2000, message = "Review can be at most 2000 characters.")
        String reviewText
) {}