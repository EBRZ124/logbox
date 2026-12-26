package com.logbox.logbox.news;

import com.logbox.logbox.entity.Article;
import com.logbox.logbox.entity.User;
import com.logbox.logbox.repository.ArticleRepository;
import com.logbox.logbox.repository.UserRepository;
import com.logbox.logbox.storage.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    /** One big tile plus a 3 x 3 grid: a page always fills complete rows. */
    static final int PAGE_SIZE = 10;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final ImageStorageService imageStorage;

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleCardDTO> getPage(int page) {
        return articleRepository
                .findAllByOrderByPublishedAtDescIdDesc(PageRequest.of(Math.max(page, 0), PAGE_SIZE))
                .map(a -> new ArticleCardDTO(
                        a.getId(),
                        a.getTitle(),
                        a.getImageUrl(),
                        a.getAuthor().getUsername(),
                        formatDate(a.getPublishedAt())));
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDetailDTO getArticle(Long id) {
        Article a = articleRepository.findWithAuthorById(id)
                .orElseThrow(() -> new NoSuchElementException("No article with id " + id));
        return new ArticleDetailDTO(
                a.getId(),
                a.getTitle(),
                a.getImageUrl(),
                a.getAuthor().getUsername(),
                formatDate(a.getPublishedAt()),
                splitParagraphs(a.getContent()));
    }

    @Override
    @Transactional
    public Long createArticle(String authorUsername, ArticleFormRequest form, MultipartFile image) {
        User author = userRepository.findByUsername(authorUsername)
                .orElseThrow(() -> new NoSuchElementException("No user called " + authorUsername));

        String title = form.title().trim();
        // Throws InvalidImageException (nothing written yet) if the upload is missing or not an image.
        String imageUrl = imageStorage.saveArticleImage(title, image);

        Article article = new Article();
        article.setTitle(title);
        article.setContent(form.content().strip());
        article.setImageUrl(imageUrl);
        article.setAuthor(author);
        article.setPublishedAt(LocalDateTime.now());

        try {
            return articleRepository.saveAndFlush(article).getId();
        } catch (RuntimeException e) {
            imageStorage.deleteQuietly(imageUrl);   // don't leave an orphan file behind
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleEditView getForEdit(Long id) {
        Article a = find(id);
        return new ArticleEditView(a.getId(), a.getTitle(), a.getContent(), a.getImageUrl());
    }

    @Override
    @Transactional
    public void updateArticle(Long id, ArticleFormRequest form, MultipartFile image) {
        Article article = find(id);
        String title = form.title().trim();
        boolean newImage = image != null && !image.isEmpty();

        String oldImageUrl = article.getImageUrl();
        String savedUrl = null;
        if (newImage) {
            savedUrl = imageStorage.saveArticleImage(title, image);   // validates first, throws InvalidImageException
            article.setImageUrl(savedUrl);
        }
        article.setTitle(title);
        article.setContent(form.content().strip());

        try {
            articleRepository.saveAndFlush(article);
        } catch (RuntimeException e) {
            imageStorage.deleteQuietly(savedUrl);
            throw e;
        }

        String newUrl = savedUrl;
        afterCompletion(
                () -> { if (newUrl != null) imageStorage.deleteQuietly(oldImageUrl); },
                () -> imageStorage.deleteQuietly(newUrl));
    }

    @Override
    @Transactional
    public void deleteArticle(Long id) {
        Article article = find(id);
        String imageUrl = article.getImageUrl();
        articleRepository.delete(article);
        articleRepository.flush();
        afterCompletion(() -> imageStorage.deleteQuietly(imageUrl), () -> { });
    }

    private Article find(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No article with id " + id));
    }

    /** Runs onCommit after a successful commit, onRollback if the transaction is rolled back. */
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

    static String formatDate(LocalDateTime time) {
        return time.format(DATE);
    }

    /** Every non-empty line becomes one paragraph (works for pasted text with or without blank lines between). */
    static List<String> splitParagraphs(String content) {
        if (content == null) {
            return List.of();
        }
        return Arrays.stream(content.split("\\R+"))
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
    }
}
