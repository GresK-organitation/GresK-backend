package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.application.command.SyncCalendarCommand;
import com.gresk.modules.agenda.application.port.in.HandleCalendarWebhookUseCase;
import com.gresk.modules.agenda.domain.model.CalendarProvider;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Atiende un aviso push de Google Calendar (canal watch) o Microsoft Graph (suscripción): busca la cuenta por el id
 * del canal o de la suscripción, comprueba el secreto que se le dio al crearlo y lanza la sincronización en segundo
 * plano. La comprobación va antes de responder, para que un aviso falso reciba un 401.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HandleCalendarWebhookService implements HandleCalendarWebhookUseCase {

    private final CalendarSyncAccountRepository accountRepository;
    private final CalendarSyncLauncher syncLauncher;

    @Override
    public void execute(HandleCalendarWebhookCommand command) {
        CalendarProvider provider = CalendarProvider.valueOf(command.provider());
        CalendarSyncAccount account = (provider == CalendarProvider.GOOGLE
                ? accountRepository.findByGoogleWatchChannelId(command.channelOrSubscriptionId())
                : accountRepository.findByOutlookSubscriptionId(command.channelOrSubscriptionId()))
                .filter(a -> Secrets.matches(a.getClientStateSecret(), command.clientStateToken()))
                .orElseThrow(() -> {
                    log.warn("Calendar webhook rejected: unknown channel or wrong secret ({})", provider);
                    return new InvalidWebhookCredentialsException();
                });

        syncLauncher.launch(new SyncCalendarCommand(account.getId().toString(), account.getPromoterId().toString()));
    }
}
