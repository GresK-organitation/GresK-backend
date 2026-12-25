package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.command.UpdateDaySheetCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;

public interface UpdateDaySheetUseCase {

    BookingDetails execute(UpdateDaySheetCommand command);
}
