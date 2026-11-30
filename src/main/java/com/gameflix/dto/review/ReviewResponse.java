package com.gameflix.dto.review;

import com.gameflix.model.GameRating;
import com.gameflix.model.Review;
import com.gameflix.model.ReviewRating;

import java.time.Instant;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID user_id,
        UUID game_id,
        String title,
        String body,
        ReviewRating rating,
        boolean is_admin_edited,
        Instant created_at,
        Instant updated_at
) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getUser().getId(),
                review.getGame().getId(),
                review.getTitle(),
                review.getBody(),
                review.getRating(),
                review.isAdminEdited(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}