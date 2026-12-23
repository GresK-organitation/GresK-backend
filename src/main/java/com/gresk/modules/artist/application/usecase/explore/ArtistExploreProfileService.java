package com.gresk.modules.artist.application.usecase.explore;

import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.port.out.explore.ArtistExploreProfileRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArtistExploreProfileService {

    private final ArtistRepository artistRepository;
    private final ArtistExploreProfileRepository profileRepository;

    @Transactional(readOnly = true)
    public ArtistExploreProfile get(String artistId, String promoterId) {
        ArtistId id = owned(artistId, promoterId);
        return profileRepository.findByArtistId(id).orElseGet(ArtistExploreProfile::defaults);
    }

    @Transactional
    public ArtistExploreProfile update(String artistId, String promoterId, ArtistExploreProfile profile) {
        profileRepository.save(owned(artistId, promoterId), profile);
        return profile;
    }

    /** Solo la promotora dueña del artista puede ver o cambiar su presencia en Explora. */
    private ArtistId owned(String artistId, String promoterId) {
        ArtistId id = ArtistId.of(artistId);
        artistRepository.findByIdAndPromoterId(id, PromoterId.of(promoterId))
                .orElseThrow(() -> new ArtistNotFoundException(ArtistId.of(artistId)));
        return id;
    }
}
