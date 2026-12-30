package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.CompleteCalendarConnectionCommand;
import com.gresk.modules.agenda.application.port.in.CompleteCalendarConnectionUseCase;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.port.out.CalendarEventMappingRepository;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

/** El intercambio con el proveedor va fuera de la transacción. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompleteCalendarConnectionService implements CompleteCalendarConnectionUseCase {

    private static final int SECRET_BYTES = 32;

    private final CalendarOAuthStates states;
    private final CalendarProviders providers;
    private final CalendarSyncAccountRepository accounts;
    private final CalendarEventMappingRepository mappings;
    private final TransactionOperations transaction;
    private final SecureRandom random = new SecureRandom();

    @Override
    public CalendarSyncAccount execute(CompleteCalendarConnectionCommand command) {
        CalendarProvider provider = command.provider();
        PromoterId promoterId = states.consume(command.state(), provider);
        accounts.findByPromoterAndProvider(promoterId, provider).ifPresent(CalendarSyncAccount::requireNotConnected);
        ExternalCalendarPort.Connection connection = providers.get(provider).connect(command.code());
        CalendarSyncAccount connected = transaction.execute(status -> save(promoterId, provider, connection));
        log.info("Calendario de {} conectado para la promotora {}", provider, promoterId);
        return connected;
    }

    private CalendarSyncAccount save(PromoterId promoterId, CalendarProvider provider, ExternalCalendarPort.Connection connection) {
        Optional<CalendarSyncAccount> previous = accounts.findByPromoterAndProvider(promoterId, provider);
        if (previous.isEmpty()) {
            return accounts.save(CalendarSyncAccount.connect(promoterId, provider, connection.accountEmail(), connection.tokens(), secret()));
        }
        CalendarSyncAccount account = previous.get();
        // Los eventos que conocíamos son de otro calendario
        if (!account.isAccountOf(connection.accountEmail())) mappings.deleteByAccount(account.getId());
        account.reconnect(connection.accountEmail(), connection.tokens(), secret());
        return accounts.save(account);
    }

    private String secret() {
        byte[] bytes = new byte[SECRET_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
