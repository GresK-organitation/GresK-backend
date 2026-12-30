package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.EventContractView;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.overview.application.port.in.GetArtistTourHistoryUseCase;
import com.gresk.modules.overview.domain.model.TourPerformance;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Junta lo que saben los eventos, las entradas y los contratos. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistTourHistoryService implements GetArtistTourHistoryUseCase {

    private static final int MAX_PERFORMANCES = 500;
    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final ArtistApi artists;
    private final EventCatalogApi events;
    private final TicketApi tickets;
    private final ContractApi contracts;

    @Override
    public List<TourPerformance> execute(UUID artistId, UUID promoterId) {
        artists.requireOwned(artistId, promoterId);
        // Otra promotora puede llevar al mismo artista en su cartel: sus ventas no se enseñan.
        List<EventView> finished = events.findFinishedOfArtist(artistId, MAX_PERFORMANCES).stream()
                .filter(event -> event.promoterId().equals(promoterId)).toList();
        List<UUID> ids = finished.stream().map(EventView::id).toList();
        Map<UUID, TicketSalesView> sales = tickets.getSales(ids);
        Map<UUID, EventContractView> contractByEvent = contracts.findMainByEvent(ids);
        return finished.stream().map(event -> toRecord(event, sales.get(event.id()), contractByEvent.get(event.id()))).toList();
    }

    private static TourPerformance toRecord(EventView event, TicketSalesView sales, EventContractView contract) {
        BigDecimal grossRevenue = event.price() == null ? null : sales.gross(event.price());
        String revenueCurrency = event.price() == null ? null : event.currency();
        BigDecimal feePaid = contract == null ? null : contract.fee();
        String feeCurrency = contract == null ? null : contract.feeCurrency();
        boolean comparable = grossRevenue != null && feePaid != null
                && revenueCurrency != null && revenueCurrency.equalsIgnoreCase(feeCurrency);
        return new TourPerformance(event.id(), event.title(), event.date().atZone(ZONE).toLocalDate(), event.city(),
                event.venueName(), event.totalCapacity(), sales.sold(), grossRevenue, revenueCurrency, feePaid, feeCurrency,
                comparable ? grossRevenue.subtract(feePaid) : null, contract == null ? "NO_CONTRACT" : contract.status());
    }
}
