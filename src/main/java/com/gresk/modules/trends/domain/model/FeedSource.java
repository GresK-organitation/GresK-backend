package com.gresk.modules.trends.domain.model;

import com.gresk.modules.trends.domain.exception.InvalidFeedSourceException;
import com.gresk.modules.trends.domain.exception.InvalidFeedSourceTransitionException;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Un medio y su feed RSS. Se modera el medio, no cada artículo: un admin lo aprueba una vez y desde entonces todo lo que traiga se
 * publica solo.
 */
@Getter
public final class FeedSource {

    private final FeedSourceId id;
    private final String name;
    private final String feedUrl;
    private final String sourceUrl;
    private final Instant requestedAt;
    private FeedSourceStatus status;
    private UUID reviewedBy;
    private Instant reviewedAt;
    private Instant lastFetchedAt;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private FeedSource(FeedSourceId id, String name, String feedUrl, String sourceUrl, Instant requestedAt, FeedSourceStatus status,
                       UUID reviewedBy, Instant reviewedAt, Instant lastFetchedAt) {
        this.id = id;
        this.name = name;
        this.feedUrl = feedUrl;
        this.sourceUrl = sourceUrl;
        this.requestedAt = requestedAt;
        this.status = status;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = reviewedAt;
        this.lastFetchedAt = lastFetchedAt;
    }

    /**
     * Queda pendiente de aprobar.
     *
     * @param sourceUrl la portada del medio; {@code null} si no se indica
     */
    public static FeedSource register(String name, String feedUrl, String sourceUrl, Instant now) {
        if (name == null || name.isBlank()) throw new InvalidFeedSourceException("El medio necesita un nombre.");
        if (!WebUrl.isValid(feedUrl)) throw new InvalidFeedSourceException("La dirección del feed tiene que empezar por http:// o https://.");
        if (sourceUrl != null && !WebUrl.isValid(sourceUrl)) {
            throw new InvalidFeedSourceException("La dirección del medio tiene que empezar por http:// o https://.");
        }
        return new FeedSource(FeedSourceId.generate(), name.strip(), feedUrl, sourceUrl, now, FeedSourceStatus.PENDING_APPROVAL,
                null, null, null);
    }

    public boolean isApproved() {
        return status == FeedSourceStatus.APPROVED;
    }

    /** Vale también para uno rechazado. Si ya estaba aprobado no cambia nada. */
    public void approve(UUID adminId, Instant now) {
        if (!isApproved()) review(FeedSourceStatus.APPROVED, adminId, now);
    }

    /** Deja de leerse. Lo que ya se publicó sigue publicado. */
    public void reject(UUID adminId, Instant now) {
        if (status == FeedSourceStatus.REJECTED) throw new InvalidFeedSourceTransitionException("Este medio ya está rechazado.");
        review(FeedSourceStatus.REJECTED, adminId, now);
    }

    public void markFetched(Instant when) {
        lastFetchedAt = when;
    }

    public SourceAttribution attribution() {
        return new SourceAttribution(name, sourceUrl);
    }

    private void review(FeedSourceStatus decision, UUID adminId, Instant now) {
        status = decision;
        reviewedBy = adminId;
        reviewedAt = now;
    }
}
