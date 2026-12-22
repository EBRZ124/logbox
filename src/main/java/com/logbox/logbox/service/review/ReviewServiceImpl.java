package com.logbox.logbox.service.review;

import com.logbox.logbox.dto.review.ReviewMapper;
import com.logbox.logbox.dto.review.ReviewRequestDTO;
import com.logbox.logbox.dto.review.ReviewResponseDTO;
import com.logbox.logbox.entity.Game;
import com.logbox.logbox.entity.Review;
import com.logbox.logbox.entity.User;
import com.logbox.logbox.exception.ResourceNotFoundException;
import com.logbox.logbox.repository.GameRepository;
import com.logbox.logbox.repository.ReviewRepository;
import com.logbox.logbox.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;

    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    @Override
    @Transactional
    public ReviewResponseDTO createReview(String username, ReviewRequestDTO request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Game game = gameRepository.findById(request.gameId())
                .orElseThrow(() -> new ResourceNotFoundException("Game not found with id: " + request.gameId()));

        Review review = reviewMapper.toEntity(request);
        review.setUser(user);
        review.setGame(game);

        String text = review.getReviewText();
        review.setReviewText(text == null || text.isBlank() ? null : text.strip());

        return reviewMapper.toResponseDTO(reviewRepository.save(review));
    }

    @Override
    public List<ReviewResponseDTO> getUserReviewsForGame(String username, Long gameId) {
        return reviewRepository.findByUser_UsernameAndGame_IdOrderByCreatedAtDesc(username, gameId)
                .stream()
                .map(reviewMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ReviewResponseDTO> getRecentReviewsForCurrentUser(int limit) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return reviewRepository.findByUser_UsernameOrderByCreatedAtDesc(username, PageRequest.of(0, limit))
                .stream()
                .map(reviewMapper::toResponseDTO)
                .toList();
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

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Long deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NoSuchElementException("Review " + reviewId + " not found"));
        Long gameId = review.getGame().getId();
        reviewRepository.delete(review);
        return gameId;
    }
}
