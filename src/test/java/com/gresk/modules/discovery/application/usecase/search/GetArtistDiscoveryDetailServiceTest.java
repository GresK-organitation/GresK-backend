package com.gresk.modules.discovery.application.usecase.search;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.application.dto.ArtistDiscoveryDetail;
import com.gresk.modules.discovery.application.usecase.InMemoryDiscovery;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.api.EventRatingView;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.shared.domain.id.ArtistId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetArtistDiscoveryDetailServiceTest {

    private final ArtistCatalogApi artists = mock(ArtistCatalogApi.class);
    private final EventCatalogApi events = mock(EventCatalogApi.class);
    private final ReviewApi reviews = mock(ReviewApi.class);
    private final InMemoryDiscovery db = new InMemoryDiscovery();
    private final GetArtistDiscoveryDetailService service = new GetArtistDiscoveryDetailService(artists, events, reviews, db.profiles);
    private final ArtistId artist = ArtistId.generate();

    private static EventView event() {
        return new EventView(UUID.randomUUID(), UUID.randomUUID(), "Bolo", null, EventView.Status.FINISHED, Instant.now(), Set.of(), null,
                null, new BigDecimal("10.00"), null, 0, null, null, List.of(), new EventView.Ratings(0, 0, 0, 0, 0, 0, 0));
    }

    @Test
    void juntaLaFichaConLosConciertosYSusNotas_aunqueNoTengaPerfilCalculado() {
        Instant created = Instant.now();
        when(artists.find(artist.value())).thenReturn(Optional.of(new ArtistProfileView(artist.value(), "Mourn", "Barcelona", Set.of(), null,
                "", 4, null, "", created)));
        EventView rated = event();
        EventView unrated = event();
        when(events.findPastOfArtist(artist.value(), 20)).thenReturn(List.of(rated, unrated));
        when(reviews.getEventRatings(List.of(rated.id(), unrated.id()))).thenReturn(Map.of(rated.id(), new EventRatingView(4.5, 3)));

        ArtistDiscoveryDetail detail = service.execute(artist);

        assertThat(detail.pastConcerts()).extracting(ArtistDiscoveryDetail.PastConcert::rating).containsExactly(new EventRatingView(4.5, 3), null);
        assertThat(detail.nextEvent()).isNull();
        assertThat(detail.profile().firstDiscoveredAt()).isEqualTo(created);
    }

    @Test
    void unArtistaQueNoExiste() {
        assertThatThrownBy(() -> service.execute(artist)).isInstanceOf(ArtistNotFoundException.class);
    }
}
