package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.usecase.PurchaseTicketCommand;
import com.gresk.modules.ticket.application.usecase.PurchasedTicket;

public interface PurchaseTicketPort {
    PurchasedTicket execute(PurchaseTicketCommand command);
}
