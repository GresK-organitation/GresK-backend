package com.gresk.modules.journal.infrastructure.adapter;

import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.modules.journal.domain.port.out.ArtistLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArtistLookupAdapter implements ArtistLookupPort {

    private final ArtistRepository artistRepositoryPort;

    @Override
    public boolean existsById(ArtistId id) {
        return artistRepositoryPort.findById(id).isPresent();
    }

    @Override
    public Optional<String> findNameById(ArtistId id) {
        return artistRepositoryPort.findById(id).map(artist -> artist.getName().value());
    }
}
