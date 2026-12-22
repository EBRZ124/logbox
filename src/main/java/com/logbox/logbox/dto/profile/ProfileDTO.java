package com.logbox.logbox.dto.profile;

import java.time.LocalDate;
import java.util.List;

public record ProfileDTO(
        String username,
        LocalDate memberSince,           // null for accounts created before the column existed
        String bio,                      // null if empty
        String profilePictureUrl,        // null -> the page shows an initial instead
        long gamesReviewed,              // number of different games, not number of reviews
        List<ProfileGameDTO> recentGames,        // up to 4
        List<ProfileReviewDTO> recentReviews) {  // written reviews only, newest first
}
