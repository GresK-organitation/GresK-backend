package com.gresk.modules.account.domain.port.out;

import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.shared.domain.id.AccountId;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Sesiones abiertas y cerradas. Todas las búsquedas van por el hash del token, nunca por el token. */
public interface RefreshTokenRepository {

    void save(RefreshToken token);

    Optional<RefreshToken> findByHash(String tokenHash);

    /** Cuenta dueña del token, para bloquearla antes de leerlo con {@link #findByHash}. */
    Optional<AccountId> findAccountByHash(String tokenHash);

    void revokeFamily(UUID familyId, Instant now);

    void revokeAll(AccountId accountId, Instant now);

    /** @return cuántos se han borrado */
    int deleteExpiredBefore(Instant instant);
}
