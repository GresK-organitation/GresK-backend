package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.application.port.in.HandleCalendarWebhookUseCase;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HandleCalendarWebhookService implements HandleCalendarWebhookUseCase {

    private final CalendarSyncAccountRepository accounts;
    private final CalendarSyncLauncher launcher;

    @Override
    public void execute(HandleCalendarWebhookCommand command) {
        CalendarSyncAccount account = accounts.findByWatchChannel(command.provider(), command.channelId())
                .filter(found -> Secrets.matches(found.getClientStateSecret(), command.secret()))
                .orElseThrow(() -> {
                    log.warn("Aviso de calendario rechazado: canal desconocido o secreto incorrecto ({})", command.provider());
                    return new InvalidWebhookCredentialsException();
                });
        launcher.launch(account);
    }
}
