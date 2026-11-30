package com.gameflix.dto.review;

import com.gameflix.model.ReviewRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateReviewRequest(
        @NotNull String gameId,
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String body,
        @NotNull ReviewRating rating
) {
}