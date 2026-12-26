package com.logbox.logbox.repository;

import com.logbox.logbox.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByUser_UsernameOrderByCreatedAtDesc(String username, Pageable pageable);
    List<Review> findByGame_IdOrderByCreatedAtDesc(Long gameId, Pageable pageable);
    List<Review> findByUser_UsernameAndGame_IdOrderByCreatedAtDesc(String username, Long gameId);
    @Query("select count(distinct r.game.id) from Review r where r.user.id = :userId")
    long countDistinctGamesByUserId(@Param("userId") Long userId);

    @Query("select r.game.id from Review r where r.user.id = :userId "
            + "group by r.game.id order by max(r.createdAt) desc")
    List<Long> findRecentGameIdsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("select r from Review r join fetch r.game where r.user.id = :userId "
            + "and r.reviewText is not null and r.reviewText <> '' "
            + "order by r.createdAt desc, r.id desc")
    List<Review> findRecentWrittenByUserId(@Param("userId") Long userId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Review r where r.game.id = :gameId")
    void deleteAllByGameId(@Param("gameId") Long gameId);
}
