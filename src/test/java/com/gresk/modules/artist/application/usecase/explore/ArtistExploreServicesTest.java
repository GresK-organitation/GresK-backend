package com.gresk.modules.artist.application.usecase.explore;

import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.application.usecase.InMemoryArtists;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.port.out.explore.ArtistExploreProfileRepository;
import com.gresk.shared.domain.id.ArtistId;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArtistExploreServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();

    private final InMemoryArtists artists = new InMemoryArtists();
    private final OwnedArtists owned = new OwnedArtists(artists);
    private final Map<ArtistId, ArtistExploreProfile> stored = new HashMap<>();
    private final ArtistExploreProfileRepository profiles = new ArtistExploreProfileRepository() {
        @Override
        public Optional<ArtistExploreProfile> findByArtistId(ArtistId artistId) {
            return Optional.ofNullable(stored.get(artistId));
        }

        @Override
        public void save(ArtistId artistId, ArtistExploreProfile profile) {
            stored.put(artistId, profile);
        }
    };

    @Test
    void sinEditarDaLosValoresPorDefectoYSoloLoCambiaSuPromotora() {
        UUID id = artists.save(Artists.of(PROMOTER, "Mourn")).getId().value();
        GetArtistExploreProfileService get = new GetArtistExploreProfileService(owned, profiles);
        UpdateArtistExploreProfileService update = new UpdateArtistExploreProfileService(owned, profiles);
        ArtistExploreProfile hidden = new ArtistExploreProfile(false, "Girona", List.of("post-punk"), List.of());

        assertThat(get.execute(id, PROMOTER)).isEqualTo(ArtistExploreProfile.defaults());
        assertThatThrownBy(() -> update.execute(id, UUID.randomUUID(), hidden)).isInstanceOf(ArtistNotFoundException.class);
        update.execute(id, PROMOTER, hidden);
        assertThat(get.execute(id, PROMOTER)).isEqualTo(hidden);
    }
}
