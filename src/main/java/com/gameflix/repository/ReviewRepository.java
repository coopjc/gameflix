package com.gameflix.repository;

import com.gameflix.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    Page<Review> findByGameId(UUID gameId, Pageable pageable);
    Page<Review> findByUserId(UUID userId, Pageable pageable);
    boolean existsByGameIdAndUserId(UUID gameId, UUID userId);
}