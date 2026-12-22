package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewRequestDTO;
import com.logbox.logbox.dto.review.ReviewResponseDTO;

import java.util.List;

public interface ReviewService {
    List<ReviewResponseDTO> getRecentReviewsForCurrentUser(int limit);
    List<ReviewResponseDTO> getRecentReviewsForGame(Long gameId, String excludeUsername, int limit);
    ReviewResponseDTO createReview(String username, ReviewRequestDTO request);
    List<ReviewResponseDTO> getUserReviewsForGame(String username, Long gameId);
    Long deleteReview(Long reviewId);   // returns the game's id

}
