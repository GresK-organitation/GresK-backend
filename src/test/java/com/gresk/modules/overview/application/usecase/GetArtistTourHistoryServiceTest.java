package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.EventContractView;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.overview.domain.model.TourPerformance;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.exception.NotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GetArtistTourHistoryServiceTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();

    private final ArtistApi artists = mock();
    private final EventCatalogApi events = mock();
    private final TicketApi tickets = mock();
    private final ContractApi contracts = mock();
    private final GetArtistTourHistoryService history = new GetArtistTourHistoryService(artists, events, tickets, contracts);

    @Test
    void juntaVentasYCache_soloDeSusConciertos() {
        EventView own = event(PROMOTER, "EUR");
        EventView foreign = event(UUID.randomUUID(), "EUR");
        when(events.findFinishedOfArtist(eq(ARTIST), anyInt())).thenReturn(List.of(own, foreign));
        when(tickets.getSales(List.of(own.id()))).thenReturn(Map.of(own.id(), new TicketSalesView(100, new BigDecimal("1900"), 5, 90)));
        when(contracts.findMainByEvent(List.of(own.id()))).thenReturn(Map.of(own.id(), contract("EUR")));

        List<TourPerformance> result = history.execute(ARTIST, PROMOTER);

        assertThat(result).singleElement().satisfies(show -> {
            assertThat(show.eventDate()).isEqualTo(LocalDate.of(2026, 5, 11)); // las 23:30 UTC ya son del día siguiente en España
            assertThat(show.grossRevenue()).isEqualByComparingTo("2000");
            assertThat(show.feePaid()).isEqualByComparingTo("1500");
            assertThat(show.estimatedMargin()).isEqualByComparingTo("500");
        });
    }

    @Test
    void conMonedasDistintas_oSinContrato_noHayMargen() {
        EventView dollars = event(PROMOTER, "USD");
        EventView noContract = event(PROMOTER, "EUR");
        when(events.findFinishedOfArtist(eq(ARTIST), anyInt())).thenReturn(List.of(dollars, noContract));
        when(tickets.getSales(List.of(dollars.id(), noContract.id())))
                .thenReturn(Map.of(dollars.id(), TicketSalesView.NONE, noContract.id(), TicketSalesView.NONE));
        when(contracts.findMainByEvent(List.of(dollars.id(), noContract.id()))).thenReturn(Map.of(dollars.id(), contract("EUR")));

        List<TourPerformance> result = history.execute(ARTIST, PROMOTER);

        assertThat(result).extracting(TourPerformance::estimatedMargin).containsOnlyNulls();
        assertThat(result.get(1).contractStatus()).isEqualTo("NO_CONTRACT");
    }

    @Test
    void artistaDeOtraPromotora_noSeConsultaNada() {
        doThrow(new NotFoundException("ARTIST_NOT_FOUND", "No existe") {}).when(artists).requireOwned(ARTIST, PROMOTER);

        assertThatThrownBy(() -> history.execute(ARTIST, PROMOTER)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(events, tickets, contracts);
    }

    private static EventView event(UUID promoterId, String currency) {
        return new EventView(UUID.randomUUID(), promoterId, "Bolo", null, EventView.Status.FINISHED, Instant.parse("2026-05-10T23:30:00Z"), Set.of(),
                new BigDecimal("20"), currency, new BigDecimal("10.00"), 300, 33, null, null, List.of(ARTIST), null);
    }

    private static EventContractView contract(String currency) {
        return new EventContractView(UUID.randomUUID(), "SIGNED", new BigDecimal("1500"), currency);
    }
}
