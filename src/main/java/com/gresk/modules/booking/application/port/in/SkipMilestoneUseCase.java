package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.SkipMilestoneCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface SkipMilestoneUseCase {

    BookingDetails execute(SkipMilestoneCommand command);
}
