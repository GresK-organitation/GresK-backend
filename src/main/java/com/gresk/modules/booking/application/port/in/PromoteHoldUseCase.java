package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.PromoteHoldCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface PromoteHoldUseCase {

    BookingDetails execute(PromoteHoldCommand command);
}
