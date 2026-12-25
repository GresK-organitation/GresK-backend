package com.gresk.shared.infrastructure.persistence.share;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Solo para leer: se escribe con las sentencias de {@link ShareLinkJpaRepository}, que no pierden visitas simultáneas. */
@Entity
@Table(name = "share_links")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShareLinkEntity {

    @Id
    @Column(length = 36, nullable = false)
    private String token;

    @Column(name = "expires_at") private Instant expiresAt;
    @Column(name = "first_viewed_at") private Instant firstViewedAt;
    @Column(name = "last_viewed_at") private Instant lastViewedAt;
    @Column(name = "view_count", nullable = false) private int viewCount;
}
