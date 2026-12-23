package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetArtistRidersUseCase {

    private final RiderRepositoryPort riderRepository;
    private final ArtistApi artists;

    @Transactional(readOnly = true)
    public List<TechnicalRider> execute(String artistId, String promoterId) {
        ArtistId id = ArtistId.of(artistId);
        artists.requireOwned(id.value(), PromoterId.of(promoterId).value());
        return riderRepository.findByArtistId(id);
    }
}
