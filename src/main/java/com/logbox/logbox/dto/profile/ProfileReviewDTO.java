package com.logbox.logbox.dto.profile;

import java.time.LocalDate;

/** One written review on a profile, with enough about the game to link to it. */
public record ProfileReviewDTO(
        Long id,                 // needed for the owner's Edit / Delete buttons
        Long gameId,
        String gameTitle,
        String coverArtUrl,
        Integer rating,          // 1..10, same scale as everywhere else
        LocalDate dateFinished,
        String reviewText) {
}
