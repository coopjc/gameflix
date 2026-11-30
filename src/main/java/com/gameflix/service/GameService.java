package com.gameflix.service;


import com.gameflix.dto.game.CreateGameRequest;
import com.gameflix.dto.game.UpdateGameRequest;
import com.gameflix.dto.review.CreateReviewRequest;
import com.gameflix.dto.review.UpdateReviewRequest;
import com.gameflix.exception.auth.UnauthorizedException;
import com.gameflix.exception.game.GameNotFoundException;
import com.gameflix.exception.game.InvalidSearchException;
import com.gameflix.exception.review.ReviewConflictException;
import com.gameflix.exception.review.ReviewNotFoundException;
import com.gameflix.model.*;
import com.gameflix.repository.GameRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final UserService userService;

    public GameService(GameRepository gameRepository, UserService userService) {
        this.gameRepository = gameRepository;
        this.userService = userService;
    }

    public Page<Game> getGames(Pageable pageable) {
        return gameRepository.findAll(pageable);
    }

    @Transactional
    public Game createGame(UUID userId, CreateGameRequest request) {
        if(!userService.isAdmin(userId)) {
            throw new UnauthorizedException("Not authorized to create games");
        }

        Game game = new Game();

        game.setTitle(request.title());
        game.setGenre(request.genre());
        game.setRating(request.rating());
        game.setReleaseYear(request.release_year());

        return gameRepository.save(game);
    }

    public Game getGameById(UUID id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new GameNotFoundException("Game not found"));
    }

    public boolean existsById(UUID id) {
        return gameRepository.existsById(id);
    }

    @Transactional
    public Game updateGame(UUID userId, UUID gameId, UpdateGameRequest request) {
        Game game = getGameById(gameId);

        if(!userService.isAdmin(userId)) {
            throw new UnauthorizedException("Not authorized to update games");
        }

        if(request.title() != null) {
            game.setTitle(request.title());
        }

        if(request.genre() != null) {
            game.setGenre(request.genre());
        }

        if(request.rating() != null) {
            game.setRating(request.rating());
        }

        if(request.releaseYear() != null) {
            game.setReleaseYear(request.releaseYear());
        }

        return gameRepository.saveAndFlush(game);
    }

    @Transactional
    public void deleteGame(UUID userId, UUID gameId) {
        if(!userService.isAdmin(userId)) {
            throw new UnauthorizedException("Not authorized to delete games");
        }

        Game game = getGameById(gameId);
        gameRepository.delete(game);
    }

    @Transactional(readOnly = true)
    public Page<Game> searchGames(String q, String genre, String rating, Pageable pageable) {
        Specification<Game> spec = Specification.allOf(
                GameSpecs.titleContains(q),
                GameSpecs.hasGenre(genre),
                GameSpecs.hasRating(parseRating(rating))
        );

        if((q == null || q.isBlank()) && (genre == null || genre.isBlank()) && (rating == null || rating.isBlank())) {
            throw new InvalidSearchException("Invalid search: no parameters");
        }

        return gameRepository.findAll(spec, pageable);
    }

    private GameRating parseRating(String rating) {
        if (rating == null || rating.isBlank()) {
            return null;
        }
        try {
            return GameRating.valueOf(rating.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidSearchException("Invalid search: no rating of " + rating);
        }
    }
}