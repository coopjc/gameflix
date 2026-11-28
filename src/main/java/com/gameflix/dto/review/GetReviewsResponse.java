package com.gameflix.dto.review;

import org.springframework.data.domain.Page;

public record GetReviewsResponse(
        Page<ReviewResponse> reviews
) {
    public static GetReviewsResponse from(Page<ReviewResponse> reviews) {
        return new GetReviewsResponse(reviews);
    }
}