package com.gameflix.dto.review;

import com.gameflix.model.ReviewRating;
import jakarta.validation.constraints.Size;

public record UpdateReviewRequest(
        @Size(max = 255, message = "Title cannot exceed 255 characters")
        String title,

        @Size(max = 255, message = "Body cannot exceed 255 characters")
        String body,

        ReviewRating rating
) {
}