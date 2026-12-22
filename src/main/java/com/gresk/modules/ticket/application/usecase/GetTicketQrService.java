package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.application.port.in.GetTicketQrUseCase;
import com.gresk.modules.ticket.application.query.GetTicketQrQuery;
import com.gresk.modules.ticket.domain.exception.InvalidTicketStateException;
import com.gresk.modules.ticket.domain.exception.TicketNotFoundException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.QrCodeGenerator;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.id.TicketId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTicketQrService implements GetTicketQrUseCase {

    private final TicketRepository tickets;
    private final QrCodeGenerator qrCodes;

    @Override
    public byte[] execute(GetTicketQrQuery query) {
        Ticket ticket = tickets.findById(new TicketId(query.ticketId()))
                .filter(found -> found.getUserId().value().equals(query.userId()))
                .orElseThrow(TicketNotFoundException::new);
        if (ticket.getQrCode() == null) throw new InvalidTicketStateException(ticket.getStatus());
        return qrCodes.renderToImage(ticket.getQrCode());
    }
}
