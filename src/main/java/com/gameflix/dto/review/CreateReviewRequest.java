package com.gameflix.dto.review;

import com.gameflix.model.ReviewRating;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateReviewRequest(
        @NotNull(message = "Game ID is required")
        String gameId,

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        @NotBlank(message = "Body is required")
        @Size(max = 255, message = "Body cannot exceed 255 characters")
        String body,

        @NotNull(message = "Rating is required")
        ReviewRating rating
) {
}