package com.gresk.modules.discovery.application.usecase.nearby;

import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.model.nearby.NearbyEvent;
import com.gresk.modules.discovery.domain.model.nearby.NearbyFilters;
import com.gresk.modules.discovery.domain.model.nearby.SearchRadius;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.Coordinates;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SearchNearbyArtistsServiceTest {

    private static final NearbyFilters FILTERS = new NearbyFilters(Coordinates.of(41, 2), new SearchRadius(1000), Set.of(), null,
            Instant.now(), Instant.now().plusSeconds(60));

    private final List<Integer> radii = new ArrayList<>();

    private NearbyArtistsResult search(int foundFrom, NearbyEvent... events) {
        return new SearchNearbyArtistsService(filters -> {
            radii.add(filters.radius().meters());
            return filters.radius().meters() >= foundFrom ? List.of(events) : List.of();
        }, ids -> ids.contains("sp-1") ? Map.of("sp-1", new LinkedTrack("Suena", "https://p")) : Map.of()).execute(FILTERS);
    }

    private static NearbyEvent event(String spotifyId) {
        return new NearbyEvent(UUID.randomUUID(), "Bolo", "Sala", Instant.now(), null, ArtistId.generate(), "Mourn", null, SizeTier.MICRO,
                spotifyId, 100);
    }

    @Test
    void cadaArtistaLlevaSuCancionSiLaTiene() {
        NearbyArtistsResult result = search(0, event("sp-1"), event("sp-2"), event(null));
        assertThat(result.filtersWereWidened()).isFalse();
        assertThat(result.results()).extracting(NearbyArtistsResult.NearbyArtist::track)
                .containsExactly(new LinkedTrack("Suena", "https://p"), null, null);
    }

    @Test
    void sinNadaCercaAmpliaHastaDosVeces() {
        assertThat(search(9000, event(null)).filtersWereWidened()).isTrue();
        assertThat(radii).containsExactly(1000, 3000, 9000);
        assertThat(search(15_000, event(null)).results()).isEmpty();
    }
}
