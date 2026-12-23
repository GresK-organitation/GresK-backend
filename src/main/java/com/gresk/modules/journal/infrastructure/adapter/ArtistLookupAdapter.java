package com.gresk.modules.journal.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.journal.domain.port.out.ArtistLookupPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArtistLookupAdapter implements ArtistLookupPort {

    private final ArtistApi artists;

    @Override
    public boolean existsById(ArtistId id) {
        return artists.find(id.value()).isPresent();
    }

    @Override
    public Optional<String> findNameById(ArtistId id) {
        return artists.find(id.value()).map(ArtistView::name);
    }
}
