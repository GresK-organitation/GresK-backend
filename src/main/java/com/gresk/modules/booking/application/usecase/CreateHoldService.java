package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.booking.application.command.CreateHoldCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.port.in.CheckExclusivityUseCase;
import com.gresk.modules.booking.application.port.in.CreateHoldUseCase;
import com.gresk.modules.booking.application.query.CheckExclusivityQuery;
import com.gresk.modules.booking.domain.exception.TerritorialExclusivityConflictException;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateHoldService implements CreateHoldUseCase {

    private final BookingRepository bookings;
    private final OwnedBookings ownedBookings;
    private final CheckExclusivityUseCase checkExclusivity;
    private final ArtistApi artists;

    @Override
    public BookingDetails execute(CreateHoldCommand command) {
        artists.requireOwned(command.artistId(), command.promoterId());
        Booking booking = Booking.create(PromoterId.of(command.promoterId()), command.artistId(), command.venue(), command.eventDate(),
                command.holdLevel(), command.holdExpiresAt(), command.milestones(), command.exclusivity(), command.notes());
        if (!command.forceIgnoreConflicts()) requireNoConflicts(command);
        return ownedBookings.details(bookings.save(booking));
    }

    private void requireNoConflicts(CreateHoldCommand command) {
        List<UUID> conflicts = checkExclusivity.execute(new CheckExclusivityQuery(command.promoterId(), command.artistId(), command.venue(),
                command.eventDate(), command.exclusivity(), null)).stream().map(booking -> booking.getId().value()).toList();
        if (!conflicts.isEmpty()) throw new TerritorialExclusivityConflictException(conflicts);
    }
}
