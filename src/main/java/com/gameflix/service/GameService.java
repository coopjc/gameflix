package com.gameflix.service;


import com.gameflix.exception.game.GameNotFoundException;
import com.gameflix.exception.game.InvalidSearchException;
import com.gameflix.model.Game;
import com.gameflix.model.GameRating;
import com.gameflix.model.GameSpecs;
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

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }


    public Page<Game> getGames(Pageable pageable) {
        return gameRepository.findAll(pageable);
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

    public Game getGameById(UUID id) {
        Optional<Game> game = gameRepository.findById(id);

        if(game.isEmpty()) {
            throw new GameNotFoundException("Game not found");
        }

        return game.get();
    }

    public boolean existsById(UUID id) {
        return gameRepository.existsById(id);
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