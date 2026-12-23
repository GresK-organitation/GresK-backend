package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.query.ArtistTimelineQuery;
import com.gresk.modules.booking.domain.model.Booking;

import java.util.List;

public interface GetArtistTimelineUseCase {

    List<Booking> execute(ArtistTimelineQuery query);
}
