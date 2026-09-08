package com.logbox.logbox.controller;

import com.logbox.logbox.dto.review.ReviewResponseDTO;
import com.logbox.logbox.service.review.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping("/me/recent")
    public ResponseEntity<List<ReviewResponseDTO>> getMyRecentReviews(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(reviewService.getRecentReviewsForCurrentUser(limit));
    }
}
