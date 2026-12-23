package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.UpdateArtistStatusUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateArtistStatusService implements UpdateArtistStatusUseCase {

    private final OwnedArtists ownedArtists;
    private final ArtistRepository artists;

    @Override
    public Artist execute(UUID artistId, UUID promoterId, ArtistStatus status) {
        Artist artist = ownedArtists.find(artistId, promoterId);
        artist.changeStatus(status);
        return artists.save(artist);
    }
}
