package com.gresk.modules.artist.application.usecase.explore;

import com.gresk.modules.artist.application.port.in.explore.GetArtistExploreProfileUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.port.out.explore.ArtistExploreProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistExploreProfileService implements GetArtistExploreProfileUseCase {

    private final OwnedArtists artists;
    private final ArtistExploreProfileRepository profiles;

    @Override
    public ArtistExploreProfile execute(UUID artistId, UUID promoterId) {
        return profiles.findByArtistId(artists.require(artistId, promoterId)).orElseGet(ArtistExploreProfile::defaults);
    }
}
