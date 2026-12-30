package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.event.api.ReservedSeatView;
import com.gresk.modules.ticket.api.EarlyAccessProvider;
import com.gresk.modules.ticket.api.event.TicketPurchasedEvent;
import com.gresk.modules.ticket.domain.exception.DuplicateTicketException;
import com.gresk.modules.ticket.domain.exception.EarlyAccessRequiredException;
import com.gresk.modules.ticket.domain.exception.TicketNotFoundException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.QrCodeGenerator;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Los pasos de la compra que tocan la base de datos, cada uno en su transacción. El cobro va entre
 * medias y fuera de ellas (ver {@link PurchaseTicketService}).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class TicketReservationService {

    private final TicketRepository ticketRepository;
    private final EventTicketingApi eventTicketing;
    private final EarlyAccessProvider earlyAccess;
    private final QrCodeGenerator qrCodeGenerator;
    private final ApplicationEventPublisher eventPublisher;

    /** Ocupa la plaza y deja la entrada pendiente de pago. */
    public ReservedTicket reserve(UUID userId, UUID eventId) {
        if (ticketRepository.existsActive(UserId.of(userId), new EventId(eventId))) {
            throw new DuplicateTicketException();
        }
        ReservedSeatView seat = eventTicketing.reserveSeat(eventId);
        // Después de la plaza: si está agotado o no está a la venta, ese es el motivo. Al fallar, la plaza queda libre.
        if (!earlyAccess.canBuy(userId, eventId)) throw new EarlyAccessRequiredException();
        Ticket ticket = ticketRepository.save(Ticket.reserve(userId, eventId, seat.price()));
        return new ReservedTicket(ticket.getId(), seat.price(), seat.currency());
    }

    /** El cobro ha ido bien: la entrada vale, tiene QR y se avisa al resto de módulos. */
    public Ticket confirm(TicketId id, UUID referralRecommendationId) {
        Ticket ticket = findForUpdate(id);
        ticket.confirmPayment(qrCodeGenerator.generate(id));
        ticketRepository.save(ticket);
        eventPublisher.publishEvent(new TicketPurchasedEvent(
                id.value(), ticket.getUserId().value(), ticket.getEventId().value(), referralRecommendationId));
        return ticket;
    }

    /**
     * Cancela una entrada pendiente de pago y libera su plaza. Si ya no está pendiente no hace nada:
     * así la plaza no se libera dos veces.
     *
     * @return si la ha cancelado
     */
    public boolean cancelPending(TicketId id) {
        Ticket ticket = findForUpdate(id);
        if (ticket.getStatus() != TicketStatus.PENDING_PAYMENT) {
            return false;
        }
        ticket.cancel();
        ticketRepository.save(ticket);
        eventTicketing.releaseSeat(ticket.getEventId().value());
        return true;
    }

    private Ticket findForUpdate(TicketId id) {
        return ticketRepository.findByIdForUpdate(id)
                .orElseThrow(TicketNotFoundException::new);
    }
}
