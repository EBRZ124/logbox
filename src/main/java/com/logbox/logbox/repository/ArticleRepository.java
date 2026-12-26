package com.logbox.logbox.repository;

import com.logbox.logbox.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Newest first. The author is loaded in the same query so the list doesn't fire one query per card. */
    @EntityGraph(attributePaths = "author")
    Page<Article> findAllByOrderByPublishedAtDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Optional<Article> findWithAuthorById(Long id);
}
