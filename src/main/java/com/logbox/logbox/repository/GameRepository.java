package com.logbox.logbox.repository;

import com.logbox.logbox.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {
    Optional<Game> findByGameTitle(String gameTitle);
    List<Game> findGameByReleaseYear(int year);
    List<Game> findGameByPublisher(String publisher);

}
