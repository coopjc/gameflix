package com.gameflix.dto.game;

import com.gameflix.model.Game;

import java.time.Instant;
import java.time.Year;
import java.util.UUID;

public record GameResponse(
        UUID id,
        String title,
        String genre,
        String rating,
        Year releaseYear,
        Instant createdAt,
        Instant updatedAt
) {
    public static GameResponse from(Game game) {
        return new GameResponse(
                game.getId(),
                game.getTitle(),
                game.getGenre(),
                game.getRating().toString(),
                game.getReleaseYear(),
                game.getCreatedAt(),
                game.getUpdatedAt()
        );
    }
}