package com.gresk.modules.review.application.command;

import java.util.UUID;

public record UpdateReviewCommand(UUID reviewId, UUID userId, ReviewSheet sheet) {}
