package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewMapper;
import com.logbox.logbox.dto.review.ReviewResponseDTO;
import com.logbox.logbox.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;

    @Override
    public List<ReviewResponseDTO> getRecentReviewsForCurrentUser(int limit) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return reviewRepository.findByUser_UsernameOrderByCreatedAtDesc(username, PageRequest.of(0, limit))
                .stream()
                .map(reviewMapper::toResponseDTO)
                .toList();
    }

    @Override
    public Optional<ReviewResponseDTO> getUserReviewForGame(String username, Long gameId) {
        return reviewRepository.findByUser_UsernameAndGame_Id(username, gameId)
                .map(reviewMapper::toResponseDTO);
    }

    @Override
    public List<ReviewResponseDTO> getRecentReviewsForGame(Long gameId, String excludeUsername, int limit) {
        return reviewRepository.findByGame_IdOrderByCreatedAtDesc(gameId, PageRequest.of(0, limit + 1))
                .stream()
                .filter(r -> excludeUsername == null || !r.getUser().getUsername().equals(excludeUsername))
                .limit(limit)
                .map(reviewMapper::toResponseDTO)
                .toList();
    }
}
