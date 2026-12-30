package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.application.command.PurchaseTicketCommand;
import com.gresk.modules.ticket.application.dto.PurchasedTicket;
import com.gresk.modules.ticket.application.port.in.PurchaseTicketUseCase;
import com.gresk.modules.ticket.domain.exception.PaymentFailedException;
import com.gresk.modules.ticket.domain.model.PaymentResult;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Compra de una entrada en tres pasos: reservar la plaza, cobrar y confirmar (o cancelar si el pago
 * falla). A propósito no es {@code @Transactional}: el cobro puede tardar y no debe tener ocupada
 * una conexión ni filas bloqueadas. Si el proceso se cae a medias, la plaza la libera
 * {@link ExpirePendingTicketsService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseTicketService implements PurchaseTicketUseCase {

    private final TicketReservationService reservations;
    private final PaymentGateway paymentGateway;

    @Override
    @Timed("gresk.usecase")
    public PurchasedTicket execute(PurchaseTicketCommand command) {
        ReservedTicket reserved = reservations.reserve(
                command.userId(), command.eventId());

        PaymentResult payment = charge(reserved);
        if (!payment.success()) {
            reservations.cancelPending(reserved.id());
            throw new PaymentFailedException();
        }
        return new PurchasedTicket(confirm(reserved, payment, command.referralRecommendationId()), paymentGateway.mode());
    }

    private PaymentResult charge(ReservedTicket reserved) {
        try {
            return paymentGateway.charge(reserved.id(), reserved.price(), reserved.currency());
        } catch (RuntimeException e) {
            log.error("La pasarela de pago ha fallado al cobrar la entrada {}", reserved.id().value(), e);
            return new PaymentResult(false, null);
        }
    }

    private Ticket confirm(ReservedTicket reserved, PaymentResult payment, UUID referralRecommendationId) {
        try {
            return reservations.confirm(reserved.id(), referralRecommendationId);
        } catch (RuntimeException e) {
            log.error("Cobro {} hecho pero la entrada {} no se ha podido confirmar: hay que devolver el importe",
                    payment.transactionId(), reserved.id().value(), e);
            throw e;
        }
    }
}
