package com.gameflix.controller;

import com.gameflix.dto.review.GetReviewsResponse;
import com.gameflix.dto.review.ReviewResponse;
import com.gameflix.dto.user.UserResponse;
import com.gameflix.model.Review;
import com.gameflix.model.User;
import com.gameflix.service.ReviewService;
import com.gameflix.service.UserService;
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
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ReviewService reviewService;

    public UserController(UserService userService, ReviewService reviewService) {
        this.userService = userService;
        this.reviewService = reviewService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal Jwt authToken) {
        User user = userService.getCurrentUser(authToken);
        return new ResponseEntity<>(UserResponse.from(user), HttpStatus.OK);
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<GetReviewsResponse> getReviews(@PathVariable("id") UUID userId,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size)
    {
        Sort sort = Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Review> reviews = reviewService.getReviewsByUser(userId, pageable);
        Page<ReviewResponse> response = reviews.map(ReviewResponse::from);

        return new ResponseEntity<>(GetReviewsResponse.from(response), HttpStatus.OK);
    }
}