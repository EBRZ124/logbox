package com.logbox.logbox.dto.review;

import java.time.LocalDate;

public record ReviewEditView(Long id, Long gameId, LocalDate dateFinished, Integer rating, String reviewText) {
}
