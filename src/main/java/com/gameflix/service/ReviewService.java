package com.gameflix.service;

import com.gameflix.dto.review.CreateReviewRequest;
import com.gameflix.dto.review.UpdateReviewRequest;
import com.gameflix.exception.review.ReviewConflictException;
import com.gameflix.exception.review.ReviewOwnershipException;
import com.gameflix.exception.review.ReviewNotFoundException;
import com.gameflix.model.Game;
import com.gameflix.model.Review;
import com.gameflix.model.User;
import com.gameflix.repository.ReviewRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final GameService gameService;
    private final UserService userService;

    public ReviewService(ReviewRepository reviewRepository, GameService gameService, UserService userService) {
        this.reviewRepository = reviewRepository;
        this.gameService = gameService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<Review> getReviewsByGame(UUID gameId, Pageable pageable) {
        Game game = gameService.getGameById(gameId);
        return reviewRepository.findByGameId(game.getId(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Review> getReviewsByUser(UUID userId, Pageable pageable) {
        User user = userService.getUserById(userId);
        return reviewRepository.findByUserId(user.getId(), pageable);
    }

    @Transactional
    public Review createReview(UUID userId, CreateReviewRequest request) {
        Game game = gameService.getGameById(UUID.fromString(request.gameId()));
        User user = userService.getUserById(userId);

        if (reviewRepository.existsByGameIdAndUserId(game.getId(), userId)) {
            throw new ReviewConflictException("Review for this game already exists");
        }

        Review review = new Review();

        review.setUser(user);
        review.setGame(game);
        review.setTitle(request.title());
        review.setBody(request.body());
        review.setRating(request.rating());

        return reviewRepository.save(review);
    }

    public Review getReviewById(UUID id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ReviewNotFoundException("Review not found"));
    }

    public boolean existsById(UUID id) {
        return reviewRepository.existsById(id);
    }

    @Transactional
    public Review updateReview(UUID userId, UUID reviewId, UpdateReviewRequest request) {
        Review review = getOwnedReview(userId, reviewId);

        if(userService.isAdmin(userId)) {
            review.setAdminEdited(true);
        }

        if(request.title() != null) {
            review.setTitle(request.title());
        }

        if(request.body() != null) {
            review.setBody(request.body());
        }

        if(request.rating() != null) {
            review.setRating(request.rating());
        }

        return reviewRepository.saveAndFlush(review);
    }

    @Transactional
    public void deleteReview(UUID userId, UUID reviewId) {
        Review review = getOwnedReview(userId, reviewId);
        reviewRepository.delete(review);
    }

    private Review getOwnedReview(UUID userId, UUID reviewId) {
        Review review = getReviewById(reviewId);

        if(userService.isAdmin(userId)) return review;

        if(!review.getUser().getId().equals(userId)) {
            throw new ReviewOwnershipException("You don't own this review");
        }

        return review;
    }
}