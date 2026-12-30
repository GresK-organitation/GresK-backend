package com.gresk.modules.account.infrastructure.persistence.adapter;

import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import com.gresk.modules.account.infrastructure.persistence.entity.RefreshTokenEntity;
import com.gresk.modules.account.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpa;

    @Override
    public void save(RefreshToken token) {
        RefreshTokenEntity entity = jpa.findById(token.id()).orElseGet(() -> new RefreshTokenEntity(
                token.id(), token.accountId().value(), token.tokenHash(), token.familyId(),
                token.expiresAt(), token.createdAt(), token.userAgent()));
        entity.close(token.revokedAt(), token.lastUsedAt());
        jpa.save(entity);
    }

    @Override
    public Optional<RefreshToken> findByHash(String tokenHash) {
        return jpa.findByTokenHash(tokenHash).map(RefreshTokenPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<AccountId> findAccountByHash(String tokenHash) {
        return jpa.findAccountIdByTokenHash(tokenHash).map(AccountId::of);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant now) {
        jpa.revokeFamily(familyId, now);
    }

    @Override
    public void revokeAll(AccountId accountId, Instant now) {
        jpa.revokeByAccount(accountId.value(), now);
    }

    @Override
    public int deleteExpiredBefore(Instant instant) {
        return jpa.deleteExpiredBefore(instant);
    }

    private static RefreshToken toDomain(RefreshTokenEntity e) {
        return new RefreshToken(e.getId(), AccountId.of(e.getAccountId()), e.getTokenHash(), e.getFamilyId(),
                e.getExpiresAt(), e.getRevokedAt(), e.getCreatedAt(), e.getLastUsedAt(), e.getUserAgent());
    }
}
