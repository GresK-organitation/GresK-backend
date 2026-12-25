package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.booking.application.port.in.GetArtistTimelineUseCase;
import com.gresk.modules.booking.application.query.ArtistTimelineQuery;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistTimelineService implements GetArtistTimelineUseCase {

    private final BookingRepository bookings;

    @Override
    public List<Booking> execute(ArtistTimelineQuery query) {
        return bookings.findByArtist(PromoterId.of(query.promoterId()), query.artistId(), query.range());
    }
}
