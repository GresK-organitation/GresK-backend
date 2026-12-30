package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.SyncCalendarUseCase;
import com.gresk.modules.agenda.domain.exception.CalendarSyncInProgressException;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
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
class CalendarSyncLauncher {

    private final SyncCalendarUseCase syncCalendar;

    @Async
    public void launch(CalendarSyncAccount account) {
        sync(account.getId(), account.getPromoterId());
    }

    /** Nunca lanza: queda apuntado en la cuenta y se vuelve a intentar en la siguiente vuelta. */
    void sync(CalendarSyncAccountId accountId, PromoterId promoterId) {
        try {
            syncCalendar.execute(accountId.value(), promoterId.value());
        } catch (CalendarSyncInProgressException e) {
            log.debug("La cuenta de calendario {} ya se estaba sincronizando", accountId);
        } catch (DomainException e) {
            log.warn("No se ha podido sincronizar la cuenta de calendario {}: {}", accountId, e.getMessage());
        } catch (RuntimeException e) {
            log.error("No se ha podido sincronizar la cuenta de calendario {}", accountId, e);
        }
    }
}
