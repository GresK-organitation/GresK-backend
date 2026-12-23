package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.logistics.application.port.in.CreateTourUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateTourService implements CreateTourUseCase {

    private final TourRepository tours;
    private final ArtistApi artists;

    @Override
    public Tour execute(UUID promoterId, UUID artistId, TourDetails details, List<TourLeg> legs) {
        artists.requireOwned(artistId, promoterId);
        return tours.save(Tour.create(PromoterId.of(promoterId), ArtistId.of(artistId), details, legs));
    }
}
