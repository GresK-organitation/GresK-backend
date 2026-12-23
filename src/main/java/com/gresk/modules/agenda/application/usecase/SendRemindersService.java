package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.SendRemindersUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.agenda.domain.port.out.ReminderMailPort;
import com.gresk.modules.promoter.api.PromoterApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Duration;
import java.time.Instant;

/**
 * Avisa por email, fuera de la transacción. Si un envío falla, los demás siguen y ese se vuelve a intentar en la siguiente vuelta hasta una
 * hora después de empezar.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SendRemindersService implements SendRemindersUseCase {

    private static final int BATCH = 200;
    private static final Duration GIVE_UP_AFTER = Duration.ofHours(1);

    private final AgendaEntryRepository entries;
    private final PromoterApi promoters;
    private final ReminderMailPort mail;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        Instant now = Instant.now();
        for (AgendaEntry entry : entries.findDueReminders(now, now.minus(GIVE_UP_AFTER), BATCH)) {
            try {
                promoters.find(entry.getPromoterId().value()).ifPresent(promoter -> {
                    mail.send(entry, promoter.email());
                    transaction.executeWithoutResult(status -> markSent(entry));
                });
            } catch (RuntimeException e) {
                log.warn("No se ha podido enviar el recordatorio de la entrada {}", entry.getId(), e);
            }
        }
    }

    /** Se vuelve a leer: han podido editarla mientras se enviaba. */
    private void markSent(AgendaEntry notified) {
        entries.findById(notified.getId()).ifPresent(entry -> {
            entry.markReminderSent(notified.getDetails().startAt());
            entries.save(entry);
        });
    }
}
