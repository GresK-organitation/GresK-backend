package com.gresk.modules.artist.infrastructure.adapters.tourhistory;

import com.gresk.modules.artist.domain.port.out.ArtistTourHistoryPort;
import com.gresk.modules.artist.domain.port.out.TourPerformanceRecord;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketSalesView;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lookup de solo lectura a event/ticket/contract — sin persistencia propia,
 * calculado en caliente, mismo patrón que EventCatalogAdapter (discovery).
 *
 * grossRevenue: suma de lo pagado por cada entrada vendida.
 * feePaid/contractStatus: contrato SIGNED más reciente vinculado al evento; si no
 * hay ninguno SIGNED, el más reciente en cualquier estado; si no hay contrato,
 * feePaid=null y contractStatus="NO_CONTRACT".
 * estimatedMargin: grossRevenue - feePaid solo si las monedas coinciden.
 */
@Component
@RequiredArgsConstructor
public class ArtistTourHistoryAdapter implements ArtistTourHistoryPort {

    private static final int MAX_PERFORMANCES = 500;

    private final EventCatalogApi        events;
    private final TicketApi              tickets;
    private final ContractRepositoryPort contractRepository;

    @Override
    public List<TourPerformanceRecord> findPastPerformances(ArtistId artistId) {
        List<EventView> finished = events.findFinishedOfArtist(artistId.value(), MAX_PERFORMANCES);
        Map<UUID, TicketSalesView> sales = tickets.getSales(finished.stream().map(EventView::id).toList());
        return finished.stream().map(event -> toRecord(event, sales.get(event.id()))).toList();
    }

    private TourPerformanceRecord toRecord(EventView event, TicketSalesView sales) {

        BigDecimal grossRevenue = null;
        String revenueCurrency = null;
        if (event.price() != null) {
            grossRevenue = sales.gross(event.price());
            revenueCurrency = event.currency();
        }

        Contract contract = preferredContract(event.id());
        BigDecimal feePaid = contract != null ? contract.getFeeAmount() : null;
        String feeCurrency = contract != null && contract.getFinancialTerms() != null
                ? contract.getFinancialTerms().feeCurrency() : null;
        String contractStatus = contract != null ? contract.getStatus().name() : "NO_CONTRACT";

        BigDecimal estimatedMargin = null;
        if (grossRevenue != null && feePaid != null
                && revenueCurrency != null && revenueCurrency.equalsIgnoreCase(feeCurrency)) {
            estimatedMargin = grossRevenue.subtract(feePaid);
        }


        return new TourPerformanceRecord(
                event.id().toString(),
                event.title(),
                event.date().atZone(ZoneOffset.UTC).toLocalDate(),
                event.city(),
                event.venueName(),
                event.totalCapacity(),
                sales.sold(),
                grossRevenue,
                revenueCurrency,
                feePaid,
                feeCurrency,
                estimatedMargin,
                contractStatus
        );
    }

    private Contract preferredContract(UUID eventId) {
        List<Contract> contracts = contractRepository.findByLinkedEventId(eventId);
        return contracts.stream()
                .filter(c -> c.getStatus() == ContractStatus.SIGNED)
                .findFirst()
                .or(() -> contracts.stream().max(Comparator.comparing(Contract::getUpdatedAt)))
                .orElse(null);
    }
}
