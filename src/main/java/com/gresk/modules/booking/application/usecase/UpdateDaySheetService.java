package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.command.UpdateDaySheetCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.UpdateDaySheetUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateDaySheetService implements UpdateDaySheetUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(UpdateDaySheetCommand command) {
        return ownedBookings.change(command.bookingId(), command.promoterId(), booking -> booking.assignDaySheet(command.daySheet()));
    }
}
