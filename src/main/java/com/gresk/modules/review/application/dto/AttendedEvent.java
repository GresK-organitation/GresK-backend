package com.gresk.modules.review.application.dto;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.ticket.api.TicketView;

/** Un concierto al que se ha ido. {@code review} es {@code null} si está por valorar. */
public record AttendedEvent(TicketView ticket, EventView event, Review review) {}
