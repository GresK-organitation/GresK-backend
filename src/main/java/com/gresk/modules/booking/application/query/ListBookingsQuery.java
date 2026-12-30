package com.gresk.modules.booking.application.query;

import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.DateRange;
import com.gresk.shared.domain.PageQuery;

import java.util.UUID;

/** @param status {@code null} para todos */
public record ListBookingsQuery(UUID promoterId, DateRange range, BookingStatus status, PageQuery page) {}
