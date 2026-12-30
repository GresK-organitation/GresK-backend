package com.gresk.modules.tastemaker.infrastructure.event;

import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;
import com.gresk.modules.tastemaker.application.port.in.AttributePurchaseUseCase;
import com.gresk.modules.ticket.api.event.TicketPurchasedEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class TastemakerModuleEventListenerTest {

    private final AttributePurchaseUseCase attributePurchase = mock(AttributePurchaseUseCase.class);
    private final TastemakerModuleEventListener listener = new TastemakerModuleEventListener(attributePurchase);

    @Test
    void soloAtribuyeLasComprasQueVienenDeUnaRecomendacion() {
        UUID ticket = UUID.randomUUID();
        UUID user = UUID.randomUUID();
        UUID event = UUID.randomUUID();
        UUID recommendation = UUID.randomUUID();

        listener.on(new TicketPurchasedEvent(ticket, user, event, null));
        verifyNoInteractions(attributePurchase);

        listener.on(new TicketPurchasedEvent(ticket, user, event, recommendation));
        verify(attributePurchase).execute(new AttributePurchaseCommand(recommendation, ticket, user, event));
    }
}
