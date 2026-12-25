package com.gresk.modules.booking.application.query;

import com.gresk.modules.booking.domain.model.valueobject.DateRange;

import java.util.UUID;

public record ArtistTimelineQuery(UUID promoterId, UUID artistId, DateRange range) {}
