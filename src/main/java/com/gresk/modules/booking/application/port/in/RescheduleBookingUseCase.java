package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.RescheduleBookingCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface RescheduleBookingUseCase {

    BookingDetails execute(RescheduleBookingCommand command);
}
