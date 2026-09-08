package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewResponseDTO;

import java.util.List;
import java.util.Optional;

public interface ReviewService {
    List<ReviewResponseDTO> getRecentReviewsForCurrentUser(int limit);
    Optional<ReviewResponseDTO> getUserReviewForGame(String username, Long gameId);
    List<ReviewResponseDTO> getRecentReviewsForGame(Long gameId, String excludeUsername, int limit);
}
