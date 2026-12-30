package com.gresk.modules.artist.application.usecase.explore;

import com.gresk.modules.artist.application.port.in.explore.UpdateArtistExploreProfileUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.port.out.explore.ArtistExploreProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateArtistExploreProfileService implements UpdateArtistExploreProfileUseCase {

    private final OwnedArtists artists;
    private final ArtistExploreProfileRepository profiles;

    @Override
    public ArtistExploreProfile execute(UUID artistId, UUID promoterId, ArtistExploreProfile profile) {
        profiles.save(artists.require(artistId, promoterId), profile);
        return profile;
    }
}
