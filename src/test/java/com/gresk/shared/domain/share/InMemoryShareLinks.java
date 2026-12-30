package com.gresk.shared.domain.share;

import com.gresk.shared.domain.port.out.ShareLinkRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Enlaces en memoria. Sirve también a los tests de los módulos que comparten documentos. */
public class InMemoryShareLinks implements ShareLinkRepository {

    private final Map<String, ShareLink> links = new HashMap<>();

    @Override
    public Optional<ShareLink> find(String token) {
        return Optional.ofNullable(links.get(token));
    }

    @Override
    public void expireAt(String token, Instant expiresAt) {
        ShareLink link = links.getOrDefault(token, ShareLink.untracked(token));
        links.put(token, new ShareLink(token, expiresAt, link.viewCount(), link.firstViewedAt(), link.lastViewedAt()));
    }

    @Override
    public void recordView(String token, Instant when) {
        ShareLink link = links.getOrDefault(token, ShareLink.untracked(token));
        links.put(token, new ShareLink(token, link.expiresAt(), link.viewCount() + 1,
                link.firstViewedAt() == null ? when : link.firstViewedAt(), when));
    }

    @Override
    public void delete(String token) {
        links.remove(token);
    }
}
