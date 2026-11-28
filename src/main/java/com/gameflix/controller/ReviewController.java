package com.gameflix.controller;

import com.gameflix.dto.auth.AuthResponse;
import com.gameflix.dto.review.CreateReviewRequest;
import com.gameflix.dto.review.GetReviewsResponse;
import com.gameflix.dto.review.ReviewResponse;
import com.gameflix.dto.review.UpdateReviewRequest;
import com.gameflix.model.Review;
import com.gameflix.security.JwtService;
import com.gameflix.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtService jwtService;

    public ReviewController(ReviewService reviewService, JwtService jwtService) {
        this.reviewService = reviewService;
        this.jwtService = jwtService;
    }

    @GetMapping("/me")
    public ResponseEntity<GetReviewsResponse> getCurrentUserReviews(@AuthenticationPrincipal Jwt authToken,
                                                                    @RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "10") int size)
    {
        Sort sort = Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        UUID userId = jwtService.extractUserId(authToken);

        Page<Review> reviews = reviewService.getReviewsByUser(userId, pageable);
        Page<ReviewResponse> response = reviews.map(ReviewResponse::from);

        return new ResponseEntity<>(GetReviewsResponse.from(response), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@AuthenticationPrincipal Jwt authToken,
                                                       @Valid @RequestBody CreateReviewRequest request)
    {
        UUID userId = jwtService.extractUserId(authToken);
        Review review = reviewService.createReview(userId, request);
        return new ResponseEntity<>(ReviewResponse.from(review), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getReview(@PathVariable UUID id) {
        Review review = reviewService.getReviewById(id);
        return new ResponseEntity<>(ReviewResponse.from(review), HttpStatus.OK);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ReviewResponse> updateReview(@AuthenticationPrincipal Jwt authToken,
                                                       @PathVariable UUID id,
                                                       @Valid @RequestBody UpdateReviewRequest request)
    {
        UUID userId = jwtService.extractUserId(authToken);
        Review review = reviewService.updateReview(userId, id, request);
        return new ResponseEntity<>(ReviewResponse.from(review), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@AuthenticationPrincipal Jwt authToken,
                                       @PathVariable UUID id)
    {
        UUID userId = jwtService.extractUserId(authToken);
        reviewService.deleteReview(userId, id);
        return ResponseEntity.noContent().build();
    }
}