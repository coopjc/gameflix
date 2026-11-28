package com.gameflix.dto.review;

import com.gameflix.model.ReviewRating;
import jakarta.validation.constraints.Size;

public record UpdateReviewRequest(
        @Size(max = 255) String title,
        @Size(max = 255) String body,
        ReviewRating rating
) {
}