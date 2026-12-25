package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.query.ListBookingsQuery;
import com.gresk.shared.domain.PageResult;

public interface ListBookingsUseCase {

    PageResult<BookingDetails> execute(ListBookingsQuery query);
}
