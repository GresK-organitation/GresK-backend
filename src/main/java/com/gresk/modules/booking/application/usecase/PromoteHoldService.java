package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.command.PromoteHoldCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.PromoteHoldUseCase;
import com.gresk.modules.booking.domain.exception.InvalidBookingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PromoteHoldService implements PromoteHoldUseCase {

    private final OwnedBookings ownedBookings;

    @Override
    public BookingDetails execute(PromoteHoldCommand command) {
        return ownedBookings.change(command.bookingId(), command.promoterId(), booking -> {
            switch (command.targetStatus()) {
                case HOLD_2 -> booking.promoteToSecondHold(command.newHoldExpiresAt());
                case CONFIRMED -> booking.confirm();
                default -> throw new InvalidBookingException("Una opción solo puede pasar a segunda opción o a confirmada");
            }
        });
    }
}
