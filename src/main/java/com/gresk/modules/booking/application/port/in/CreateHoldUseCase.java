package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.CreateHoldCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface CreateHoldUseCase {

    BookingDetails execute(CreateHoldCommand command);
}
