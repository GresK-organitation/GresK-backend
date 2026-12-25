package com.gresk.modules.review.infrastructure.web.dto;

import java.util.UUID;

public record FollowingReviewResponse(ReviewResponse review, UUID authorId, String authorName, String eventTitle, String eventCoverImage) {}
