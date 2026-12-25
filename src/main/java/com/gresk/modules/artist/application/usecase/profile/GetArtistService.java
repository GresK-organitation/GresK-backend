package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.GetArtistUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistService implements GetArtistUseCase {

    private final OwnedArtists ownedArtists;

    @Override
    public Artist execute(UUID artistId, UUID promoterId) {
        return ownedArtists.find(artistId, promoterId);
    }
}
