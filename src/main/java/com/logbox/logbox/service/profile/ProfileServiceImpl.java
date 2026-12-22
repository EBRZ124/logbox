package com.logbox.logbox.service.profile;

import com.logbox.logbox.dto.profile.ProfileDTO;
import com.logbox.logbox.dto.profile.ProfileGameDTO;
import com.logbox.logbox.dto.profile.ProfileReviewDTO;
import com.logbox.logbox.entity.Game;
import com.logbox.logbox.entity.User;
import com.logbox.logbox.exception.ResourceNotFoundException;
import com.logbox.logbox.repository.GameRepository;
import com.logbox.logbox.repository.ReviewRepository;
import com.logbox.logbox.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private static final int RECENT_GAMES = 4;
    private static final int RECENT_REVIEWS = 10;

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final GameRepository gameRepository;

    @Override
    @Transactional(readOnly = true)
    public ProfileDTO getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("No user called " + username));

        long gamesReviewed = reviewRepository.countDistinctGamesByUserId(user.getId());

        // ids come back newest-review-first; findAllById doesn't keep that order, so re-sort by it
        List<Long> recentGameIds = reviewRepository
                .findRecentGameIdsByUserId(user.getId(), PageRequest.of(0, RECENT_GAMES));
        Map<Long, Game> gamesById = gameRepository.findAllById(recentGameIds).stream()
                .collect(Collectors.toMap(Game::getId, Function.identity()));
        List<ProfileGameDTO> recentGames = recentGameIds.stream()
                .map(gamesById::get)
                .filter(Objects::nonNull)
                .map(g -> new ProfileGameDTO(g.getId(), g.getTitle(), g.getCoverArtUrl()))
                .toList();

        List<ProfileReviewDTO> recentReviews = reviewRepository
                .findRecentWrittenByUserId(user.getId(), PageRequest.of(0, RECENT_REVIEWS))
                .stream()
                .map(r -> new ProfileReviewDTO(
                        r.getGame().getId(),
                        r.getGame().getTitle(),
                        r.getGame().getCoverArtUrl(),
                        r.getRating(),
                        r.getDateFinished(),
                        r.getReviewText()))
                .toList();

        return new ProfileDTO(
                user.getUsername(),
                user.getCreatedAt() == null ? null : user.getCreatedAt().toLocalDate(),
                user.getBio() == null || user.getBio().isBlank() ? null : user.getBio(),
                user.getProfilePictureUrl(),
                gamesReviewed,
                recentGames,
                recentReviews);
    }
}
