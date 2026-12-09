package com.gresk.modules.discovery.application.usecase;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogInfo;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.ArtistRatingBreakdown;
import com.gresk.modules.discovery.domain.port.out.ArtistRatingPort;
import com.gresk.modules.discovery.domain.port.out.EventCatalogPort;
import com.gresk.modules.discovery.domain.port.out.EventRatingSummary;
import com.gresk.modules.discovery.domain.port.out.PastEventInfo;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetArtistDiscoveryDetailUseCaseTest {

    @Mock private ArtistCatalogPort artistCatalogPort;
    @Mock private ArtistDiscoveryProfileRepository profileRepository;
    @Mock private EventCatalogPort eventCatalogPort;
    @Mock private ArtistRatingPort artistRatingPort;
    @InjectMocks private GetArtistDiscoveryDetailUseCase useCase;

    @Test
    void incluyeEventosPasadosConNotaYDesgloseDeValoraciones() {
        ArtistId artistId = ArtistId.of(UUID.randomUUID().toString());
        when(artistCatalogPort.findById(artistId)).thenReturn(Optional.of(new ArtistCatalogInfo(
                artistId.toString(), "Artista", "Madrid", List.of(), null, null, 4.0,
                null, null, null, Instant.now())));
        when(profileRepository.findByArtistId(artistId)).thenReturn(Optional.empty());
        when(eventCatalogPort.findNextUpcomingEvent(artistId)).thenReturn(Optional.empty());

        PastEventInfo rated = new PastEventInfo("e1", "Con nota", Instant.now().minusSeconds(86400), "Madrid", "Sala");
        PastEventInfo unrated = new PastEventInfo("e2", "Sin nota", Instant.now().minusSeconds(172800), "Madrid", "Sala");
        when(eventCatalogPort.findPastEvents(any(), anyInt())).thenReturn(List.of(rated, unrated));
        when(artistRatingPort.findEventRatings(anyCollection()))
                .thenReturn(Map.of("e1", new EventRatingSummary(4.5, 3)));
        ArtistRatingBreakdown breakdown = new ArtistRatingBreakdown(3, 4.5, 4.0, 4.2, 3.8, 4.1, 4.3);
        when(artistRatingPort.findBreakdown(artistId)).thenReturn(breakdown);

        var detail = useCase.execute(artistId);

        assertEquals(breakdown, detail.ratingBreakdown());
        assertEquals(2, detail.pastEvents().size());
        assertEquals(4.5, detail.pastEvents().get(0).rating().orElseThrow().avgOverall());
        assertTrue(detail.pastEvents().get(1).rating().isEmpty());
    }
}
