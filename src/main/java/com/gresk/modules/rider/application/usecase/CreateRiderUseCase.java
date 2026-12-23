package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.rider.application.command.CreateRiderCommand;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateRiderUseCase {

    private final RiderRepositoryPort riderRepository;
    private final ArtistApi artists;

    @Transactional
    public TechnicalRider execute(CreateRiderCommand command) {
        ArtistId artistId   = ArtistId.of(command.artistId());
        PromoterId promoterId = PromoterId.of(command.promoterId());

        artists.requireOwned(artistId.value(), promoterId.value());

        TechnicalRider rider = TechnicalRider.create(artistId, promoterId, command.name());
        return riderRepository.save(rider);
    }
}
