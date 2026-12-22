package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.domain.exception.AccountNotFoundException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.modules.account.domain.port.out.AccountRepositoryPort;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuspendAccountUseCase {
    private final AccountRepositoryPort accountRepository;
    private final RefreshTokenRepository refreshTokens;

    /** También cierra sus sesiones: como mucho sigue dentro lo que le quede a su access token. */
    @Transactional
    public void execute(UUID promoterId) {

        Account account = accountRepository.findByIdForUpdate(AccountId.of(promoterId))
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + promoterId));

        account.suspend();
        accountRepository.save(account);
        refreshTokens.revokeAll(account.getId(), Instant.now());
    }
}
