package com.logbox.logbox.news;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

public interface ArticleService {

    /** One page of articles, newest first. A page number below 0 is treated as 0. */
    Page<ArticleCardDTO> getPage(int page);

    /** @throws java.util.NoSuchElementException if there is no such article */
    ArticleDetailDTO getArticle(Long id);

    /**
     * Publishes a new article under the given author and returns its id.
     *
     * @throws com.logbox.logbox.storage.InvalidImageException if the image is missing or not a JPEG/PNG/WebP
     */
    @PreAuthorize("hasRole('ADMIN')")
    Long createArticle(String authorUsername, ArticleFormRequest form, MultipartFile image);

    /** @throws java.util.NoSuchElementException if there is no such article */
    @PreAuthorize("hasRole('ADMIN')")
    ArticleEditView getForEdit(Long id);

    /**
     * Changes the title and text. The image is only replaced when a new file is given (null or empty keeps the
     * current one). The author and the publish date stay as they were.
     *
     * @throws java.util.NoSuchElementException if there is no such article
     * @throws com.logbox.logbox.storage.InvalidImageException if a new image is given but isn't a JPEG/PNG/WebP
     */
    @PreAuthorize("hasRole('ADMIN')")
    void updateArticle(Long id, ArticleFormRequest form, MultipartFile image);

    /** Deletes the article and its image file. @throws java.util.NoSuchElementException if there is no such article */
    @PreAuthorize("hasRole('ADMIN')")
    void deleteArticle(Long id);
}
