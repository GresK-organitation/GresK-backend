package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.port.in.ConfirmShowUseCase;
import com.gresk.modules.show.domain.exception.IncompleteShowException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfirmShowService implements ConfirmShowUseCase {

    private final OwnedShows ownedShows;
    private final VenueApi venues;

    @Override
    public Show execute(UUID showId, UUID promoterId) {
        return ownedShows.changeStatus(showId, promoterId, show -> {
            requireVerifiedVenue(show.getVenueBooking());
            show.confirm();
        });
    }

    private void requireVerifiedVenue(VenueBooking booking) {
        if (booking != null && venues.find(booking.venueId().value()).filter(VenueView::verified).isEmpty()) {
            throw new IncompleteShowException("Para confirmar, el equipo de Gresk tiene que verificar antes la ficha técnica del recinto");
        }
    }
}
