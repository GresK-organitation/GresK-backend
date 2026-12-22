package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las entradas de una persona en cualquier estado, la última compra primero. */
public interface GetUserTicketsUseCase {

    PageResult<Ticket> execute(UUID userId, PageQuery page);
}
