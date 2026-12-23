package com.gresk.modules.artist.infrastructure.adapter.tourhistory;

import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import com.gresk.modules.artist.domain.port.out.metrics.TourHistoryPort;
import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.EventContractView;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Los conciertos pasados de un artista, calculados al momento con lo que saben los eventos, las entradas y los contratos.
 *
 * <p>El margen estimado es lo pagado por las entradas menos el caché, y solo si están en la misma moneda.
 */
@Component
@RequiredArgsConstructor
public class TourHistoryAdapter implements TourHistoryPort {

    private static final int MAX_PERFORMANCES = 500;

    private final EventCatalogApi events;
    private final TicketApi tickets;
    private final ContractApi contracts;

    @Override
    public List<TourPerformanceRecord> findPastPerformances(ArtistId artistId) {
        List<EventView> finished = events.findFinishedOfArtist(artistId.value(), MAX_PERFORMANCES);
        List<UUID> ids = finished.stream().map(EventView::id).toList();
        Map<UUID, TicketSalesView> sales = tickets.getSales(ids);
        Map<UUID, EventContractView> contractByEvent = contracts.findMainByEvent(ids);
        return finished.stream().map(event -> toRecord(event, sales.get(event.id()), contractByEvent.get(event.id()))).toList();
    }

    private static TourPerformanceRecord toRecord(EventView event, TicketSalesView sales, EventContractView contract) {
        BigDecimal grossRevenue = event.price() == null ? null : sales.gross(event.price());
        String revenueCurrency = event.price() == null ? null : event.currency();
        BigDecimal feePaid = contract == null ? null : contract.fee();
        String feeCurrency = contract == null ? null : contract.feeCurrency();
        boolean comparable = grossRevenue != null && feePaid != null
                && revenueCurrency != null && revenueCurrency.equalsIgnoreCase(feeCurrency);
        return new TourPerformanceRecord(event.id().toString(), event.title(),
                event.date().atZone(ZoneOffset.UTC).toLocalDate(), event.city(), event.venueName(), event.totalCapacity(),
                sales.sold(), grossRevenue, revenueCurrency, feePaid, feeCurrency,
                comparable ? grossRevenue.subtract(feePaid) : null, contract == null ? "NO_CONTRACT" : contract.status());
    }
}
