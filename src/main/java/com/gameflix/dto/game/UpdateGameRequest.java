package com.gameflix.dto.game;

import com.gameflix.model.GameRating;
import com.gameflix.model.ReviewRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Year;

public record UpdateGameRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String genre,
        @NotNull GameRating rating,
        @NotNull @PastOrPresent Year releaseYear
) {
}