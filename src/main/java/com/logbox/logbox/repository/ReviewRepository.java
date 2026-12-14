package com.logbox.logbox.repository;

import com.logbox.logbox.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByUser_UsernameOrderByCreatedAtDesc(String username, Pageable pageable);
    List<Review> findByGame_IdOrderByCreatedAtDesc(Long gameId, Pageable pageable);
    List<Review> findByUser_UsernameAndGame_IdOrderByCreatedAtDesc(String username, Long gameId);
}
