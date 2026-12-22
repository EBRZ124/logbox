package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewEditRequest;
import com.logbox.logbox.dto.review.ReviewEditView;
import com.logbox.logbox.entity.Review;
import com.logbox.logbox.exception.ResourceNotFoundException;
import com.logbox.logbox.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OwnReviewServiceImpl implements OwnReviewService {

    private final ReviewRepository reviewRepository;

    @Override
    @Transactional(readOnly = true)
    public ReviewEditView getOwnReview(Long reviewId, String username) {
        Review review = findOwned(reviewId, username);
        return new ReviewEditView(review.getId(), review.getGame().getId(),
                review.getDateFinished(), review.getRating(), review.getReviewText());
    }

    @Override
    @Transactional
    public void updateOwnReview(Long reviewId, String username, ReviewEditRequest form) {
        Review review = findOwned(reviewId, username);
        review.setDateFinished(form.dateFinished());
        review.setRating(form.rating());
        review.setReviewText(form.reviewText() == null || form.reviewText().isBlank() ? null : form.reviewText().trim());
        // createdAt is left alone, so the review keeps its place in "recent reviews"
        reviewRepository.save(review);
    }

    @Override
    @Transactional
    public Long deleteOwnReview(Long reviewId, String username) {
        Review review = findOwned(reviewId, username);
        Long gameId = review.getGame().getId();
        reviewRepository.delete(review);
        return gameId;
    }

    private Review findOwned(Long reviewId, String username) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + reviewId + " not found"));
        if (!review.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your review");
        }
        return review;
    }
}
