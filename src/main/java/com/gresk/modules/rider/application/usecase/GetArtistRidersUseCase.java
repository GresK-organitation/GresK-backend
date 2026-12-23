package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.ArtistId;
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
    private final ArtistRepository artistRepository;

    @Transactional(readOnly = true)
    public List<TechnicalRider> execute(String artistId, String promoterId) {
        artistRepository.findByIdAndPromoterId(ArtistId.of(artistId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ArtistNotFoundException(artistId));
        return riderRepository.findByArtistId(ArtistId.of(artistId));
    }
}
