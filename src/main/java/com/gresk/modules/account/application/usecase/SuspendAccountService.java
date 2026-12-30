package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.port.in.SuspendAccountUseCase;
import com.gresk.modules.account.domain.exception.AccountNotFoundException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuspendAccountService implements SuspendAccountUseCase {
    private final AccountRepository accounts;
    private final RefreshTokenRepository refreshTokens;

    /** También cierra sus sesiones: como mucho sigue dentro lo que le quede a su access token. */
    @Override
    @Transactional
    public void execute(UUID accountId) {

        Account account = accounts.findByIdForUpdate(AccountId.of(accountId))
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        account.suspend();
        accounts.save(account);
        refreshTokens.revokeAll(account.getId(), Instant.now());
    }
}
