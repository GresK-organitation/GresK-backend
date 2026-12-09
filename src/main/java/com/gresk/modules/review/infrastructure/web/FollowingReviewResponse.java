package com.gresk.modules.review.infrastructure.web;

/** Reseña de alguien a quien sigues: la reseña ({@link ReviewResponse}) + autor y evento. */
public record FollowingReviewResponse(
        ReviewResponse review,
        String authorId,
        String authorName,
        String eventTitle,
        String eventCoverImage
) {}
