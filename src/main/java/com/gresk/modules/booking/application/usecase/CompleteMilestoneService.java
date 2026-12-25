package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.command.CompleteMilestoneCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.CompleteMilestoneUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CompleteMilestoneService implements CompleteMilestoneUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(CompleteMilestoneCommand command) {
        return ownedBookings.change(command.bookingId(), command.promoterId(),
                booking -> booking.completeMilestone(command.milestoneId(), command.notes()));
    }
}
