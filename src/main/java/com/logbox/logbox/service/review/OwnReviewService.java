package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewEditRequest;
import com.logbox.logbox.dto.review.ReviewEditView;

public interface OwnReviewService {

    ReviewEditView getOwnReview(Long reviewId, String username);

    void updateOwnReview(Long reviewId, String username, ReviewEditRequest form);

    /** @return the id of the game the review was for, so the caller can go back to its page */
    Long deleteOwnReview(Long reviewId, String username);
}
