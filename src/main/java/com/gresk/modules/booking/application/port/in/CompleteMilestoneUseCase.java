package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.CompleteMilestoneCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface CompleteMilestoneUseCase {

    BookingDetails execute(CompleteMilestoneCommand command);
}
