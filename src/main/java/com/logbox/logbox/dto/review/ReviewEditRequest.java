package com.logbox.logbox.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** The fields of the review form when editing. The game never changes, so it isn't part of this. */
public record ReviewEditRequest(
        @NotNull(message = "Pick the date you finished the game.")
        @PastOrPresent(message = "The date can't be in the future.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dateFinished,

        @NotNull(message = "Choose a rating.")
        @Min(value = 1, message = "Choose a rating.")
        @Max(value = 10, message = "Choose a rating.")
        Integer rating,

        @Size(max = 2000, message = "A review can be at most 2000 characters.")
        String reviewText) {
}
