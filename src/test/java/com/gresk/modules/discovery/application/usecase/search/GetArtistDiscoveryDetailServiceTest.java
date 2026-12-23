package com.gresk.modules.discovery.application.usecase.search;

import com.gresk.modules.discovery.domain.port.out.ArtistCatalogInfo;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.EventCatalogPort;
import com.gresk.modules.discovery.domain.port.out.PastEventInfo;
import com.gresk.modules.review.api.ArtistRatingsView;
import com.gresk.modules.review.api.EventRatingView;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.shared.domain.id.ArtistId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetArtistDiscoveryDetailServiceTest {

    @Mock private ArtistCatalogPort artistCatalogPort;
    @Mock private ArtistDiscoveryProfileRepository profileRepository;
    @Mock private EventCatalogPort eventCatalogPort;
    @Mock private ReviewApi reviews;
    @InjectMocks private GetArtistDiscoveryDetailService useCase;

    @Test
    void incluyeEventosPasadosConNotaYDesgloseDeValoraciones() {
        ArtistId artistId = ArtistId.of(UUID.randomUUID().toString());
        when(artistCatalogPort.findById(artistId)).thenReturn(Optional.of(new ArtistCatalogInfo(
                artistId.toString(), "Artista", "Madrid", List.of(), null, null, 4.0,
                null, null, null, Instant.now())));
        when(profileRepository.findByArtistId(artistId)).thenReturn(Optional.empty());
        when(eventCatalogPort.findNextUpcomingEvent(artistId)).thenReturn(Optional.empty());

        UUID ratedId = UUID.randomUUID();
        PastEventInfo rated = new PastEventInfo(ratedId.toString(), "Con nota", Instant.now().minusSeconds(86400), "Madrid", "Sala");
        PastEventInfo unrated = new PastEventInfo(UUID.randomUUID().toString(), "Sin nota", Instant.now().minusSeconds(172800), "Madrid", "Sala");
        when(eventCatalogPort.findPastEvents(any(), anyInt())).thenReturn(List.of(rated, unrated));
        when(reviews.getEventRatings(anyCollection()))
                .thenReturn(Map.of(ratedId, new EventRatingView(4.5, 3)));
        ArtistRatingsView breakdown = new ArtistRatingsView(3, 4.5, 4.0, 4.2, 3.8, 4.1, 4.3);
        when(reviews.getArtistRatings(artistId.value())).thenReturn(breakdown);

        var detail = useCase.execute(artistId);

        assertEquals(breakdown, detail.ratingBreakdown());
        assertEquals(2, detail.pastEvents().size());
        assertEquals(4.5, detail.pastEvents().get(0).rating().orElseThrow().avgOverall());
        assertTrue(detail.pastEvents().get(1).rating().isEmpty());
    }
}
