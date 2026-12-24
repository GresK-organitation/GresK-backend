package com.gresk.modules.email.application.usecase;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/** Sincroniza sin hacer esperar a quien avisa. Es otra clase porque {@code @Async} va por el proxy. */
@Slf4j
@Component
@RequiredArgsConstructor
class GmailSyncLauncher {

    private final MailboxSync mailboxSync;

    @Async
    public void launch(PromoterId promoterId) {
        sync(promoterId);
    }

    /** Nunca lanza: queda apuntado en la cuenta y se vuelve a intentar en la siguiente lectura periódica. */
    void sync(PromoterId promoterId) {
        try {
            mailboxSync.sync(promoterId);
        } catch (DomainException e) {
            log.warn("No se ha podido sincronizar el Gmail de la promotora {}: {}", promoterId, e.getCode());
        } catch (RuntimeException e) {
            log.error("No se ha podido sincronizar el Gmail de la promotora {}", promoterId, e);
        }
    }
}
