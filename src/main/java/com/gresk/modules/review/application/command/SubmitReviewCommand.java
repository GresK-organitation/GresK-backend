package com.gresk.modules.review.application.command;

import java.util.UUID;

public record SubmitReviewCommand(UUID userId, UUID ticketId, UUID eventId, ReviewSheet sheet) {}
