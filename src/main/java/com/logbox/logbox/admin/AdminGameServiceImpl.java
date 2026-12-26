package com.logbox.logbox.admin;

import com.logbox.logbox.entity.Game;
import com.logbox.logbox.entity.GameScreenshot;
import com.logbox.logbox.repository.GameRepository;
import com.logbox.logbox.repository.ReviewRepository;
import com.logbox.logbox.storage.ImageStorageService;
import com.logbox.logbox.storage.InvalidImageException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Admin-only game management. The class-level @PreAuthorize is the real lock; the /admin/** rule in
 * SecurityConfig is a second one, so forgetting one of them doesn't expose anything.
 *
 * Order of work matters here: validate everything first, then write files, then touch the database.
 * If the database save fails, files written during this call are deleted again. Old images that get
 * replaced are only deleted after the database commit succeeded.
 */
@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminGameServiceImpl implements AdminGameService {

    static final int MAX_SCREENSHOTS = 3;

    private final GameRepository gameRepository;
    private final ReviewRepository reviewRepository;
    private final ImageStorageService imageStorage;

    @Override
    @Transactional(readOnly = true)
    public GameEditView getForEdit(Long gameId) {
        Game game = find(gameId);
        List<GameEditView.Screenshot> shots = game.getScreenshots().stream()
                .map(s -> new GameEditView.Screenshot(s.getId(), s.getImageUrl()))
                .toList();
        return new GameEditView(game.getId(), game.getTitle(), game.getCoverArtUrl(), game.getBannerUrl(), shots);
    }

    @Override
    @Transactional(readOnly = true)
    public GameFormRequest getFormFor(Long gameId) {
        Game game = find(gameId);
        return new GameFormRequest(game.getTitle(), game.getReleaseYear(), game.getPublisher(), game.getDescription());
    }

    @Override
    @Transactional
    public Long createGame(GameFormRequest form, MultipartFile cover, MultipartFile banner,
                           List<MultipartFile> screenshots) {
        String title = form.title().trim();
        if (gameRepository.existsByTitleIgnoreCase(title)) {
            throw new InvalidImageException("A game called \"" + title + "\" already exists.");
        }
        List<MultipartFile> shots = nonEmpty(screenshots);
        if (shots.size() > MAX_SCREENSHOTS) {
            throw new InvalidImageException("You can upload at most " + MAX_SCREENSHOTS + " screenshots.");
        }
        // validate everything before writing anything
        imageStorage.validate(cover, "Cover image");
        imageStorage.validate(banner, "Banner image");
        shots.forEach(s -> imageStorage.validate(s, "Screenshot"));

        List<String> written = new ArrayList<>();
        try {
            Game game = new Game();
            apply(game, form);
            game.setCoverArtUrl(track(written, imageStorage.saveCover(title, cover)));
            game.setBannerUrl(track(written, imageStorage.saveBanner(title, banner)));

            int order = 1;
            for (MultipartFile shot : shots) {
                game.getScreenshots().add(newScreenshot(game, track(written, imageStorage.saveScreenshot(title, shot)), order++));
            }
            return gameRepository.save(game).getId();
        } catch (RuntimeException e) {
            written.forEach(imageStorage::deleteQuietly);
            throw e;
        }
    }

    @Override
    @Transactional
    public void updateGame(Long gameId, GameFormRequest form, MultipartFile cover, MultipartFile banner,
                           List<Long> removeScreenshotIds, List<MultipartFile> newScreenshots) {
        Game game = find(gameId);
        String title = form.title().trim();
        if (gameRepository.existsByTitleIgnoreCaseAndIdNot(title, gameId)) {
            throw new InvalidImageException("Another game is already called \"" + title + "\".");
        }

        List<Long> remove = removeScreenshotIds == null ? List.of() : removeScreenshotIds;
        List<GameScreenshot> kept = game.getScreenshots().stream()
                .filter(s -> !remove.contains(s.getId()))
                .toList();
        List<MultipartFile> added = nonEmpty(newScreenshots);
        if (kept.size() + added.size() > MAX_SCREENSHOTS) {
            throw new InvalidImageException("A game can have at most " + MAX_SCREENSHOTS
                    + " screenshots. Tick \"remove\" on some current ones first.");
        }

        boolean newCover = cover != null && !cover.isEmpty();
        boolean newBanner = banner != null && !banner.isEmpty();
        if (newCover) imageStorage.validate(cover, "Cover image");
        if (newBanner) imageStorage.validate(banner, "Banner image");
        added.forEach(s -> imageStorage.validate(s, "Screenshot"));

        List<String> written = new ArrayList<>();
        List<String> toDeleteAfterCommit = new ArrayList<>();
        try {
            apply(game, form);

            if (newCover) {
                toDeleteAfterCommit.add(game.getCoverArtUrl());
                game.setCoverArtUrl(track(written, imageStorage.saveCover(title, cover)));
            }
            if (newBanner) {
                toDeleteAfterCommit.add(game.getBannerUrl());
                game.setBannerUrl(track(written, imageStorage.saveBanner(title, banner)));
            }

            game.getScreenshots().stream()
                    .filter(s -> remove.contains(s.getId()))
                    .forEach(s -> toDeleteAfterCommit.add(s.getImageUrl()));
            game.getScreenshots().removeIf(s -> remove.contains(s.getId())); // orphanRemoval deletes the rows

            for (MultipartFile shot : added) {
                game.getScreenshots().add(newScreenshot(game, track(written, imageStorage.saveScreenshot(title, shot)), 0));
            }
            int order = 1;
            for (GameScreenshot s : game.getScreenshots()) {
                s.setDisplayOrder(order++);
            }
            gameRepository.saveAndFlush(game);
        } catch (RuntimeException e) {
            written.forEach(imageStorage::deleteQuietly);
            throw e;
        }

        afterCommit(() -> toDeleteAfterCommit.forEach(imageStorage::deleteQuietly),
                () -> written.forEach(imageStorage::deleteQuietly));
    }

    @Override
    @Transactional
    public void deleteGame(Long gameId) {
        // Reviews first (bulk delete), so nothing still points at the game when it goes.
        // This runs before the game is loaded, because the bulk delete clears the persistence context.
        reviewRepository.deleteAllByGameId(gameId);

        Game game = find(gameId);
        List<String> files = new ArrayList<>();
        files.add(game.getCoverArtUrl());
        files.add(game.getBannerUrl());
        game.getScreenshots().forEach(s -> files.add(s.getImageUrl()));

        gameRepository.delete(game);   // screenshots are removed with it (cascade)
        gameRepository.flush();

        // Files go only once the database delete is committed. deleteQuietly ignores null and built-in images.
        afterCommit(() -> files.forEach(imageStorage::deleteQuietly), () -> { });
    }

    // ---- helpers ----

    private Game find(Long id) {
        return gameRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Game " + id + " not found"));
    }

    private void apply(Game game, GameFormRequest form) {
        game.setTitle(form.title().trim());
        game.setReleaseYear(form.releaseYear());
        game.setPublisher(blankToNull(form.publisher()));
        game.setDescription(blankToNull(form.description()));
    }

    private static GameScreenshot newScreenshot(Game game, String url, int order) {
        GameScreenshot s = new GameScreenshot();
        s.setGame(game);
        s.setImageUrl(url);
        s.setDisplayOrder(order);
        return s;
    }

    private static String track(List<String> written, String url) {
        written.add(url);
        return url;
    }

    private static List<MultipartFile> nonEmpty(List<MultipartFile> files) {
        if (files == null) return List.of();
        return files.stream().filter(f -> f != null && !f.isEmpty()).toList();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** Runs onCommit after a successful commit, or onRollback if the transaction is rolled back. */
    private static void afterCommit(Runnable onCommit, Runnable onRollback) {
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
