package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.RenewGmailWatchesUseCase;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.shared.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
class RenewGmailWatchesService implements RenewGmailWatchesUseCase {

    private static final Duration MARGIN = Duration.ofDays(2);

    private final GmailAccountRepository accounts;
    private final GmailWatches watches;

    @Override
    public void execute() {
        Instant limit = Instant.now().plus(MARGIN);
        for (GmailAccount account : accounts.findActive()) {
            if (!account.needsWatch(limit)) continue;
            try {
                watches.watch(account);
            } catch (DomainException e) {
                log.warn("No se han podido renovar los avisos de Gmail de la promotora {}: {}", account.getPromoterId(), e.getCode());
            } catch (RuntimeException e) {
                log.error("No se han podido renovar los avisos de Gmail de la promotora {}", account.getPromoterId(), e);
            }
        }
    }
}
