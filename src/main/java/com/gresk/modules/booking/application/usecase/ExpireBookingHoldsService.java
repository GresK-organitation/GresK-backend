package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.port.in.ExpireBookingHoldsUseCase;
import com.gresk.modules.booking.domain.model.BookingId;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;

/** Una transacción por reserva: si una falla, las demás caducan igual. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpireBookingHoldsService implements ExpireBookingHoldsUseCase {

    private final BookingRepository bookings;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        Instant now = Instant.now();
        for (BookingId id : bookings.findWithHoldExpired(now)) {
            try {
                transaction.executeWithoutResult(status -> expire(id, now));
            } catch (RuntimeException e) {
                log.error("No se ha podido caducar la opción de la reserva {}", id, e);
            }
        }
    }

    /** Se vuelve a leer: mientras tanto han podido confirmarla o cancelarla. */
    private void expire(BookingId id, Instant now) {
        bookings.findById(id).filter(booking -> booking.hasExpiredHold(now)).ifPresent(booking -> {
            booking.expire();
            bookings.save(booking);
        });
    }
}
