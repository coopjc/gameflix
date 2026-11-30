package com.gameflix.controller;

import com.gameflix.dto.auth.AuthResponse;
import com.gameflix.dto.review.CreateReviewRequest;
import com.gameflix.dto.review.GetReviewsResponse;
import com.gameflix.dto.review.ReviewResponse;
import com.gameflix.dto.review.UpdateReviewRequest;
import com.gameflix.model.Review;
import com.gameflix.model.User;
import com.gameflix.security.JwtService;
import com.gameflix.service.ReviewService;
import com.gameflix.service.UserService;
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
    private final UserService userService;

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<GetReviewsResponse> getCurrentUserReviews(@AuthenticationPrincipal Jwt authToken,
                                                                    @RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "10") int size)
    {
        Sort sort = Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        User currentUser = userService.getCurrentUser(authToken);

        Page<Review> reviews = reviewService.getReviewsByUser(currentUser.getId(), pageable);
        Page<ReviewResponse> response = reviews.map(ReviewResponse::from);

        return new ResponseEntity<>(GetReviewsResponse.from(response), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@AuthenticationPrincipal Jwt authToken,
                                                       @Valid @RequestBody CreateReviewRequest request)
    {
        User currentUser = userService.getCurrentUser(authToken);
        Review review = reviewService.createReview(currentUser.getId(), request);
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
        User currentUser = userService.getCurrentUser(authToken);
        Review review = reviewService.updateReview(currentUser.getId(), id, request);
        return new ResponseEntity<>(ReviewResponse.from(review), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@AuthenticationPrincipal Jwt authToken,
                                       @PathVariable UUID id)
    {
        User currentUser = userService.getCurrentUser(authToken);
        reviewService.deleteReview(currentUser.getId(), id);
        return ResponseEntity.noContent().build();
    }
}