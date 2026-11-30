package com.gameflix.dto.game;

import com.gameflix.model.GameRating;
import com.gameflix.model.ReviewRating;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Year;

public record CreateGameRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        @NotBlank(message = "Genre is required")
        @Size(max = 255, message = "Genre cannot exceed 255 characters")
        String genre,

        @NotNull(message = "Rating is required")
        GameRating rating,

        @NotNull(message = "Release year is required")
        @PastOrPresent(message = "Invalid year format")
        Year release_year
) {
}