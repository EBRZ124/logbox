package com.logbox.logbox.repository;

import com.logbox.logbox.entity.Game;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {
    Optional<Game> findByTitle(String title);
    List<Game> findGamesByReleaseYear(int year);
    List<Game> findGamesByPublisher(String publisher);
    List<Game> findByTitleContainingIgnoreCaseOrPublisherContainingIgnoreCase(String title, String publisher, Sort sort);

    boolean existsByTitleIgnoreCase(String title);
    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);

    @Query("SELECT g FROM Game g LEFT JOIN g.reviews r GROUP BY g.id ORDER BY COUNT(r) DESC")
    List<Game> findPopularGames(Pageable pageable);
}
