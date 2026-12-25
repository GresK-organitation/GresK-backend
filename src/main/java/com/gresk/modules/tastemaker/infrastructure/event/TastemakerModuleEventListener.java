package com.gresk.modules.tastemaker.infrastructure.event;

import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;
import com.gresk.modules.tastemaker.application.port.in.AttributePurchaseUseCase;
import com.gresk.modules.ticket.api.event.TicketPurchasedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Escucha las compras para saber qué recomendaciones venden. Si falla, la compra ya está hecha y no se toca. */
@Component
@RequiredArgsConstructor
public class TastemakerModuleEventListener {

    private final AttributePurchaseUseCase attributePurchase;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(TicketPurchasedEvent event) {
        if (event.referralRecommendationId() == null) return;
        attributePurchase.execute(new AttributePurchaseCommand(event.referralRecommendationId(), event.ticketId(), event.userId(), event.eventId()));
    }
}
