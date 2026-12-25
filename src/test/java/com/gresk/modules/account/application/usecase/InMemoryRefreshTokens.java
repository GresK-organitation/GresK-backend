package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import com.gresk.shared.domain.id.AccountId;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

class InMemoryRefreshTokens implements RefreshTokenRepository {

    private final Map<String, RefreshToken> byHash = new LinkedHashMap<>();

    /** Sesiones que todavía se pueden renovar. */
    long open(AccountId accountId) {
        return byHash.values().stream().filter(token -> token.accountId().equals(accountId) && !token.isRevoked()).count();
    }

    @Override
    public void save(RefreshToken token) {
        byHash.put(token.tokenHash(), token);
    }

    @Override
    public Optional<RefreshToken> findByHash(String tokenHash) {
        return Optional.ofNullable(byHash.get(tokenHash));
    }

    @Override
    public Optional<AccountId> findAccountByHash(String tokenHash) {
        return findByHash(tokenHash).map(RefreshToken::accountId);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant now) {
        revoke(token -> token.familyId().equals(familyId), now);
    }

    @Override
    public void revokeAll(AccountId accountId, Instant now) {
        revoke(token -> token.accountId().equals(accountId), now);
    }

    @Override
    public int deleteExpiredBefore(Instant instant) {
        int before = byHash.size();
        byHash.values().removeIf(token -> token.expiresAt().isBefore(instant));
        return before - byHash.size();
    }

    private void revoke(Predicate<RefreshToken> which, Instant now) {
        byHash.replaceAll((hash, token) -> which.test(token) && !token.isRevoked() ? token.usedAt(now) : token);
    }
}
