package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.query.CheckExclusivityQuery;
import com.gresk.modules.booking.domain.model.Booking;

import java.util.List;

public interface CheckExclusivityUseCase {

    /** Las reservas del artista con las que chocaría. */
    List<Booking> execute(CheckExclusivityQuery query);
}
