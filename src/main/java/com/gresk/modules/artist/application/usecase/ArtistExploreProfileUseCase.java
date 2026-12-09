package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.domain.exception.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.ArtistExploreProfile;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.ArtistExploreProfileRepositoryPort;
import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArtistExploreProfileUseCase {

    private final ArtistRepositoryPort artistRepository;
    private final ArtistExploreProfileRepositoryPort profileRepository;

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
                .orElseThrow(() -> new ArtistNotFoundException(artistId));
        return id;
    }
}
