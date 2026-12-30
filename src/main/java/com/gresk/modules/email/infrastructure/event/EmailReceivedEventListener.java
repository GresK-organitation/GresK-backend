package com.gresk.modules.email.infrastructure.event;

import com.gresk.modules.email.api.event.EmailReceivedEvent;
import com.gresk.modules.email.application.port.in.ProcessEmailUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Clasifica los correos en segundo plano, cuando ya están guardados. */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailReceivedEventListener {

    private final ProcessEmailUseCase processEmail;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEmailReceived(EmailReceivedEvent event) {
        try {
            processEmail.execute(event.emailId());
        } catch (RuntimeException e) {
            // Nadie espera la respuesta: el trabajo periódico lo recoge después
            log.error("No se ha podido clasificar el correo {}", event.emailId(), e);
        }
    }
}
