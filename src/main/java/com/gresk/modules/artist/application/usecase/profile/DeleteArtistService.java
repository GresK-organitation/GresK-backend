package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.DeleteArtistUseCase;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteArtistService implements DeleteArtistUseCase {

    private final OwnedArtists ownedArtists;
    private final ArtistRepository artists;

    @Override
    public void execute(UUID artistId, UUID promoterId) {
        artists.deleteById(ownedArtists.require(artistId, promoterId));
    }
}
