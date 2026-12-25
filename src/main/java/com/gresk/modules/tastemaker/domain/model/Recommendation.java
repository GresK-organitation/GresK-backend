package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Lo que un creador recomienda: un concierto, un artista, un recinto o una lista. Nace en borrador, se publica y se puede retirar. */
public final class Recommendation {

    private static final int MAX_NOTE_LENGTH = 1000;

    private final RecommendationId id;
    private final TastemakerId tastemakerId;
    private final RecommendationTargetType targetType;
    private final UUID targetId;
    private final String note;
    private final SponsorshipInfo sponsorship;
    private final Instant createdAt;
    private RecommendationStatus status;
    private boolean conflictOfInterest;
    private Instant publishedAt;
    private Instant retractedAt;
    private Instant updatedAt;

    private Recommendation(RecommendationId id, TastemakerId tastemakerId, RecommendationTargetType targetType, UUID targetId, String note,
                           SponsorshipInfo sponsorship, RecommendationStatus status, boolean conflictOfInterest, Instant createdAt,
                           Instant publishedAt, Instant retractedAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.tastemakerId = Objects.requireNonNull(tastemakerId);
        this.targetType = Objects.requireNonNull(targetType);
        this.targetId = Objects.requireNonNull(targetId);
        this.note = validNote(note);
        this.sponsorship = Objects.requireNonNull(sponsorship);
        this.status = Objects.requireNonNull(status);
        this.conflictOfInterest = conflictOfInterest;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.publishedAt = publishedAt;
        this.retractedAt = retractedAt;
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Recommendation draft(TastemakerId tastemakerId, RecommendationTargetType targetType, UUID targetId, String note,
                                       SponsorshipInfo sponsorship) {
        Instant now = Instant.now();
        return new Recommendation(RecommendationId.generate(), tastemakerId, targetType, targetId, note, sponsorship,
                RecommendationStatus.DRAFT, false, now, null, null, now);
    }

    public static Recommendation reconstitute(RecommendationId id, TastemakerId tastemakerId, RecommendationTargetType targetType, UUID targetId,
                                              String note, SponsorshipInfo sponsorship, RecommendationStatus status, boolean conflictOfInterest,
                                              Instant createdAt, Instant publishedAt, Instant retractedAt, Instant updatedAt) {
        return new Recommendation(id, tastemakerId, targetType, targetId, note, sponsorship, status, conflictOfInterest, createdAt,
                publishedAt, retractedAt, updatedAt);
    }

    /** @param conflictOfInterest lo calcula el servidor en este momento y ya no cambia; nunca lo declara el creador */
    public void publish(boolean conflictOfInterest) {
        if (status == RecommendationStatus.PUBLISHED) throw new InvalidRecommendationException("La recomendación ya está publicada");
        if (status == RecommendationStatus.RETRACTED) {
            throw new InvalidRecommendationException("No se puede publicar una recomendación retirada");
        }
        status = RecommendationStatus.PUBLISHED;
        this.conflictOfInterest = conflictOfInterest;
        publishedAt = Instant.now();
        updatedAt = publishedAt;
    }

    public void retract() {
        if (!isPublished()) throw new InvalidRecommendationException("Solo se puede retirar una recomendación publicada");
        status = RecommendationStatus.RETRACTED;
        retractedAt = Instant.now();
        updatedAt = retractedAt;
    }

    public boolean isPublished() {
        return status == RecommendationStatus.PUBLISHED;
    }

    public boolean isPublishedFor(RecommendationTargetType type, UUID target) {
        return isPublished() && targetType == type && targetId.equals(target);
    }

    private static String validNote(String note) {
        if (note == null || note.isBlank()) return null;
        if (note.length() > MAX_NOTE_LENGTH) {
            throw new InvalidRecommendationException("La nota no puede superar " + MAX_NOTE_LENGTH + " caracteres");
        }
        return note.strip();
    }

    public RecommendationId getId() { return id; }
    public TastemakerId getTastemakerId() { return tastemakerId; }
    public RecommendationTargetType getTargetType() { return targetType; }
    public UUID getTargetId() { return targetId; }
    public String getNote() { return note; }
    public SponsorshipInfo getSponsorship() { return sponsorship; }
    public RecommendationStatus getStatus() { return status; }
    public boolean isConflictOfInterest() { return conflictOfInterest; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getRetractedAt() { return retractedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
