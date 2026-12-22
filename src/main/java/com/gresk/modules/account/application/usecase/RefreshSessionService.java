package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.dto.Session;
import com.gresk.modules.account.application.port.in.RefreshSessionUseCase;
import com.gresk.modules.account.domain.exception.InvalidRefreshTokenException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.modules.account.domain.port.out.AccountRepositoryPort;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Rotación con detección de reutilización. La cuenta se bloquea antes de leer el token: dos usos simultáneos del
 * mismo pasan de uno en uno, y el segundo ya lo encuentra gastado.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshSessionService implements RefreshSessionUseCase {

    private final AccountRepositoryPort accounts;
    private final RefreshTokenRepository refreshTokens;
    private final SessionIssuer sessions;

    /** Al rechazar el token hay que conservar la revocación de la familia: esa excepción no deshace nada. */
    @Override
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Session execute(String rawToken, String userAgent) {
        if (rawToken == null || rawToken.isBlank()) throw new InvalidRefreshTokenException();
        String hash = Secrets.sha256(rawToken);

        AccountId accountId = refreshTokens.findAccountByHash(hash).orElseThrow(InvalidRefreshTokenException::new);
        Account account = accounts.findByIdForUpdate(accountId).orElseThrow(InvalidRefreshTokenException::new);
        RefreshToken token = refreshTokens.findByHash(hash).orElseThrow(InvalidRefreshTokenException::new);

        Instant now = Instant.now();
        if (token.isRevoked()) {
            log.warn("Refresh token ya usado o cerrado, cuenta {}: se cierra la familia {}", accountId.value(), token.familyId());
            refreshTokens.revokeFamily(token.familyId(), now);
            throw new InvalidRefreshTokenException();
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            refreshTokens.revokeAll(accountId, now);
            throw new InvalidRefreshTokenException();
        }
        if (token.isExpired(now)) throw new InvalidRefreshTokenException();

        return sessions.rotate(account, token, userAgent);
    }
}
