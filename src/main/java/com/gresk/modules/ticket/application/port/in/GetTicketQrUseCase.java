package com.gresk.modules.ticket.application.port.in;

import com.gresk.modules.ticket.application.query.GetTicketQrQuery;

/** La imagen PNG del QR de una entrada propia y ya pagada. */
public interface GetTicketQrUseCase {

    byte[] execute(GetTicketQrQuery query);
}
