package com.gameflix.dto.game;

import com.gameflix.model.GameRating;
import com.gameflix.model.ReviewRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Year;

public record UpdateGameRequest(
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String genre,

        GameRating rating,

        @PastOrPresent(message = "Invalid year format")
        Year releaseYear
) {
}