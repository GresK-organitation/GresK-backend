package com.gresk.shared.infrastructure.persistence.share;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;

public interface ShareLinkJpaRepository extends JpaRepository<ShareLinkEntity, String> {

    /** Suma una visita; crea la fila si el enlace es anterior a este registro. */
    @Modifying
    @Query(value = """
            INSERT INTO share_links (token, first_viewed_at, last_viewed_at, view_count)
            VALUES (:token, :now, :now, 1)
            ON CONFLICT (token) DO UPDATE SET
                first_viewed_at = COALESCE(share_links.first_viewed_at, :now),
                last_viewed_at  = :now,
                view_count      = share_links.view_count + 1
            """, nativeQuery = true)
    void recordView(String token, Instant now);

    @Modifying
    @Query(value = """
            INSERT INTO share_links (token, expires_at) VALUES (:token, :expiresAt)
            ON CONFLICT (token) DO UPDATE SET expires_at = :expiresAt
            """, nativeQuery = true)
    void expireAt(String token, Instant expiresAt);
}
