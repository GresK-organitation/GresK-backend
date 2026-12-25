package com.gresk.shared.infrastructure.persistence.share;

import com.gresk.shared.domain.port.out.ShareLinkRepository;
import com.gresk.shared.domain.share.ShareLink;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional
class ShareLinkPersistenceAdapter implements ShareLinkRepository {

    private final ShareLinkJpaRepository jpa;

    @Override
    @Transactional(readOnly = true)
    public Optional<ShareLink> find(String token) {
        return jpa.findById(token).map(link -> new ShareLink(
                token, link.getExpiresAt(), link.getViewCount(), link.getFirstViewedAt(), link.getLastViewedAt()));
    }

    @Override
    public void expireAt(String token, Instant expiresAt) {
        jpa.expireAt(token, expiresAt);
    }

    @Override
    public void recordView(String token, Instant when) {
        jpa.recordView(token, when);
    }

    @Override
    public void delete(String token) {
        jpa.deleteById(token);
    }
}
