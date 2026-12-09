package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
import com.gresk.modules.artist.domain.exception.ArtistNotFoundException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetArtistRidersUseCase {

    private final RiderRepositoryPort riderRepository;
    private final ArtistRepositoryPort artistRepository;

    @Transactional(readOnly = true)
    public List<TechnicalRider> execute(String artistId, String promoterId) {
        artistRepository.findByIdAndPromoterId(ArtistId.of(artistId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ArtistNotFoundException(artistId));
        return riderRepository.findByArtistId(ArtistId.of(artistId));
    }
}
