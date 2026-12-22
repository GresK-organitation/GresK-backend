package com.gresk.modules.review.api.event;

import java.util.UUID;

/** Alguien ha escrito una reseña, verificada o no. */
public record ReviewSubmittedEvent(UUID userId) {}
