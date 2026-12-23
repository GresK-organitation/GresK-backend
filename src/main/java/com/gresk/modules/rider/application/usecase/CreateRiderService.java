package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.rider.application.command.CreateRiderCommand;
import com.gresk.modules.rider.application.port.in.CreateRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderTemplate;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateRiderService implements CreateRiderUseCase {

    private final RiderRepository riders;
    private final ArtistApi artists;

    @Override
    public Rider execute(CreateRiderCommand command) {
        artists.requireOwned(command.artistId(), command.promoterId());
        Optional<RiderTemplate> template = RiderTemplate.find(command.template());
        RiderSheet sheet = template.map(chosen -> chosen.sheet(command.name())).orElseGet(() -> RiderSheet.named(command.name()));
        return riders.save(Rider.create(ArtistId.of(command.artistId()), PromoterId.of(command.promoterId()), sheet,
                template.map(RiderTemplate::getItems).orElse(List.of())));
    }
}
