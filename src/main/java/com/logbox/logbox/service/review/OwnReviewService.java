package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewEditRequest;
import com.logbox.logbox.dto.review.ReviewEditView;

/**
 * Edit and delete for a user's OWN reviews. Every method takes the logged-in username and refuses
 * (AccessDeniedException, shown as a 403) when the review belongs to someone else.
 * Admins deleting anyone's review is separate: ReviewService.deleteReview.
 */
public interface OwnReviewService {

    ReviewEditView getOwnReview(Long reviewId, String username);

    void updateOwnReview(Long reviewId, String username, ReviewEditRequest form);

    /** @return the id of the game the review was for, so the caller can go back to its page */
    Long deleteOwnReview(Long reviewId, String username);
}
