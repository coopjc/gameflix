package com.gameflix.controller;

import com.gameflix.dto.game.CreateGameRequest;
import com.gameflix.dto.game.GameResponse;
import com.gameflix.dto.game.UpdateGameRequest;
import com.gameflix.dto.review.CreateReviewRequest;
import com.gameflix.dto.review.GetReviewsResponse;
import com.gameflix.dto.review.ReviewResponse;
import com.gameflix.dto.review.UpdateReviewRequest;
import com.gameflix.model.Game;
import com.gameflix.model.Review;
import com.gameflix.model.User;
import com.gameflix.service.GameService;
import com.gameflix.service.ReviewService;
import com.gameflix.service.UserService;
import jakarta.validation.Valid;
import org.hibernate.sql.Update;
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
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;
    private final ReviewService reviewService;
    private final UserService userService;

    public GameController(GameService gameService, ReviewService reviewService, UserService userService) {
        this.gameService = gameService;
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<GameResponse> createGame(@AuthenticationPrincipal Jwt authToken,
                                                   @Valid @RequestBody CreateGameRequest request)
    {
        User currentUser = userService.getCurrentUser(authToken);
        Game game = gameService.createGame(currentUser.getId(), request);
        return new ResponseEntity<>(GameResponse.from(game), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<GameResponse> updateGame(@AuthenticationPrincipal Jwt authToken,
                                                   @PathVariable UUID id,
                                                   @Valid @RequestBody UpdateGameRequest request)
    {
        User currentUser = userService.getCurrentUser(authToken);
        Game game = gameService.updateGame(currentUser.getId(), id, request);
        return new ResponseEntity<>(GameResponse.from(game), HttpStatus.OK);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(@AuthenticationPrincipal Jwt authToken,
                                           @PathVariable UUID id)
    {
        User currentUser = userService.getCurrentUser(authToken);
        gameService.deleteGame(currentUser.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<GetReviewsResponse> getReviews(@PathVariable("id") UUID gameId,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size)
    {
        Sort sort = Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Review> reviews = reviewService.getReviewsByGame(gameId, pageable);
        Page<ReviewResponse> response = reviews.map(ReviewResponse::from);

        return new ResponseEntity<>(GetReviewsResponse.from(response), HttpStatus.OK);
    }

}