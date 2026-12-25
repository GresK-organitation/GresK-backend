package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.command.PurchaseTicketCommand;
import com.gresk.modules.ticket.application.dto.PurchasedTicket;

/** Compra una entrada: reserva la plaza, cobra y confirma. */
public interface PurchaseTicketUseCase {

    PurchasedTicket execute(PurchaseTicketCommand command);
}
