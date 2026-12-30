package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.command.SkipMilestoneCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.SkipMilestoneUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SkipMilestoneService implements SkipMilestoneUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(SkipMilestoneCommand command) {
        return ownedBookings.change(command.bookingId(), command.promoterId(),
                booking -> booking.skipMilestone(command.milestoneId(), command.reason()));
    }
}
