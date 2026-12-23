package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.GetArtistByIdUseCase;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistByIdService implements GetArtistByIdUseCase {

    private final ArtistRepository artistRepository;

    @Override
    public Artist execute(String artistId, String promoterId) {
        return artistRepository
                .findByIdAndPromoterId(ArtistId.of(artistId), PromoterId.of(promoterId))
                .orElseThrow(() -> new ArtistNotFoundException(ArtistId.of(artistId)));
    }
}
