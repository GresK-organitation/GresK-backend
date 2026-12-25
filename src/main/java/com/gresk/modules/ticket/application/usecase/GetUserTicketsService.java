package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.application.port.in.GetUserTicketsUseCase;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetUserTicketsService implements GetUserTicketsUseCase {

    private final TicketRepository tickets;

    @Override
    public PageResult<Ticket> execute(UUID userId, PageQuery page) {
        return tickets.findByUser(UserId.of(userId), page);
    }
}
