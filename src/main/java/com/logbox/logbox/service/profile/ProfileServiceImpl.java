package com.logbox.logbox.service.profile;

import com.logbox.logbox.dto.profile.ProfileDTO;
import com.logbox.logbox.dto.profile.ProfileEditRequest;
import com.logbox.logbox.dto.profile.ProfileEditView;
import com.logbox.logbox.dto.profile.ProfileGameDTO;
import com.logbox.logbox.dto.profile.ProfileReviewDTO;
import com.logbox.logbox.entity.Game;
import com.logbox.logbox.entity.User;
import com.logbox.logbox.exception.ResourceNotFoundException;
import com.logbox.logbox.repository.GameRepository;
import com.logbox.logbox.repository.ReviewRepository;
import com.logbox.logbox.repository.UserRepository;
import com.logbox.logbox.storage.ImageStorageService;
import com.logbox.logbox.storage.InvalidImageException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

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
    private final ImageStorageService imageStorage;

    @Override
    @Transactional(readOnly = true)
    public ProfileDTO getProfile(String username) {
        User user = find(username);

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
                        r.getId(),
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

    @Override
    @Transactional(readOnly = true)
    public ProfileEditView getForEdit(String username) {
        User user = find(username);
        return new ProfileEditView(user.getUsername(), user.getBio(), user.getProfilePictureUrl());
    }

    @Override
    @Transactional
    public String updateProfile(String currentUsername, ProfileEditRequest form,
                                MultipartFile picture, boolean removePicture) {
        User user = find(currentUsername);
        String newUsername = form.username().trim();

        if (userRepository.existsByUsernameIgnoreCaseAndIdNot(newUsername, user.getId())) {
            throw new ProfileException("username", "That username is already taken.");
        }

        boolean newPicture = picture != null && !picture.isEmpty();
        if (newPicture) {
            try {
                imageStorage.validate(picture, "Profile picture");
            } catch (InvalidImageException e) {
                throw new ProfileException("picture", e.getMessage());
            }
        }

        String oldPictureUrl = user.getProfilePictureUrl();
        String savedUrl = null;
        String deleteAfterCommit = null;

        if (newPicture) {
            savedUrl = imageStorage.saveAvatar(newUsername, picture);
            user.setProfilePictureUrl(savedUrl);
            deleteAfterCommit = oldPictureUrl;
        } else if (removePicture) {
            user.setProfilePictureUrl(null);
            deleteAfterCommit = oldPictureUrl;
        }

        user.setUsername(newUsername);
        user.setBio(form.bio() == null || form.bio().isBlank() ? null : form.bio().trim());

        try {
            userRepository.saveAndFlush(user);
        } catch (RuntimeException e) {
            imageStorage.deleteQuietly(savedUrl);
            throw e;
        }

        String oldToDelete = deleteAfterCommit;
        String newToCleanOnRollback = savedUrl;
        afterCompletion(
                () -> imageStorage.deleteQuietly(oldToDelete),
                () -> imageStorage.deleteQuietly(newToCleanOnRollback));

        return newUsername;
    }

    private User find(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("No user called " + username));
    }

    private static void afterCompletion(Runnable onCommit, Runnable onRollback) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            onCommit.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) onCommit.run();
                else onRollback.run();
            }
        });
    }
}
