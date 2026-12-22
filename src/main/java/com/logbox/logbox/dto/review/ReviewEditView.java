package com.logbox.logbox.dto.review;

import java.time.LocalDate;

/** An existing review, as the edit form needs it. */
public record ReviewEditView(Long id, Long gameId, LocalDate dateFinished, Integer rating, String reviewText) {
}
