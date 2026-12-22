package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.port.in.LogoutUseCase;
import com.gresk.modules.account.domain.port.out.AccountRepositoryPort;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/** Bloquea la cuenta antes de cerrar: una renovación en curso no puede dejar viva una sesión nueva. */
@Service
@Transactional
@RequiredArgsConstructor
public class LogoutService implements LogoutUseCase {

    private final AccountRepositoryPort accounts;
    private final RefreshTokenRepository refreshTokens;

    @Override
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return;
        String hash = Secrets.sha256(refreshToken);
        refreshTokens.findAccountByHash(hash).flatMap(accounts::findByIdForUpdate)
                .flatMap(account -> refreshTokens.findByHash(hash))
                .ifPresent(token -> refreshTokens.revokeFamily(token.familyId(), Instant.now()));
    }

    @Override
    public void logoutAll(UUID accountId) {
        accounts.findByIdForUpdate(AccountId.of(accountId))
                .ifPresent(account -> refreshTokens.revokeAll(account.getId(), Instant.now()));
    }
}
