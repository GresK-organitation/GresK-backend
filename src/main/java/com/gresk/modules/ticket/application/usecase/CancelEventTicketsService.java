package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.application.port.in.CancelEventTicketsUseCase;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Las filas van bloqueadas: una compra o un escaneo a medias espera y luego ve la entrada cancelada. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CancelEventTicketsService implements CancelEventTicketsUseCase {

    private final TicketRepository tickets;

    @Override
    public void execute(UUID eventId) {
        Instant now = Instant.now();
        List<Ticket> active = tickets.findActiveForUpdate(new EventId(eventId));
        for (Ticket ticket : active) {
            ticket.cancelWithEvent(now);
            tickets.save(ticket);
        }
        log.info("Concierto {} cancelado: {} entradas canceladas, {} por devolver", eventId, active.size(),
                active.stream().filter(ticket -> ticket.getRefundDueAt() != null).count());
    }
}
