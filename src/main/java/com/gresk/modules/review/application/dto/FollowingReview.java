package com.gresk.modules.review.application.dto;

import com.gresk.modules.event.api.EventView;

/** Reseña de alguien a quien se sigue. {@code event} es {@code null} si ya no existe. */
public record FollowingReview(ReviewDetails details, EventView event) {}
