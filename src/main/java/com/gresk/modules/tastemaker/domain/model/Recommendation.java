package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * La recomendación de un tastemaker sobre un evento, artista, venue o
 * lista curada. El conflicto de interés es un snapshot calculado por el
 * servidor en el momento de publicar (nunca autodeclarado) — ver
 * {@link #publish(boolean)} y PublishRecommendationUseCase, que es quien
 * decide ese booleano combinando los puertos cross-módulo disponibles.
 */
public final class Recommendation {

    private static final int MAX_NOTE_LENGTH = 1000;

    private final RecommendationId id;
    private final TastemakerId tastemakerId;
    private final RecommendationTargetType targetType;
    private final UUID targetId;
    private String note;
    private final SponsorshipInfo sponsorship;
    private RecommendationStatus status;
    private boolean conflictOfInterest;
    private final Instant createdAt;
    private Instant publishedAt;
    private Instant retractedAt;
    private Instant updatedAt;

    private Recommendation(RecommendationId id, TastemakerId tastemakerId, RecommendationTargetType targetType,
                            UUID targetId, String note, SponsorshipInfo sponsorship, RecommendationStatus status,
                            boolean conflictOfInterest, Instant createdAt, Instant publishedAt,
                            Instant retractedAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "RecommendationId is required");
        this.tastemakerId = Objects.requireNonNull(tastemakerId, "TastemakerId is required");
        this.targetType = Objects.requireNonNull(targetType, "RecommendationTargetType is required");
        this.targetId = Objects.requireNonNull(targetId, "targetId is required");
        this.sponsorship = Objects.requireNonNull(sponsorship, "SponsorshipInfo is required");
        this.status = Objects.requireNonNull(status, "RecommendationStatus is required");
        this.conflictOfInterest = conflictOfInterest;
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt is required");
        this.publishedAt = publishedAt;
        this.retractedAt = retractedAt;
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt is required");
        this.note = validateNote(note);
    }

    public static Recommendation draft(TastemakerId tastemakerId, RecommendationTargetType targetType,
                                        UUID targetId, String note, SponsorshipInfo sponsorship) {
        Instant now = Instant.now();
        return new Recommendation(RecommendationId.generate(), tastemakerId, targetType, targetId,
                note, sponsorship, RecommendationStatus.DRAFT, false, now, null, null, now);
    }

    public static Recommendation reconstitute(RecommendationId id, TastemakerId tastemakerId,
                                               RecommendationTargetType targetType, UUID targetId, String note,
                                               SponsorshipInfo sponsorship, RecommendationStatus status,
                                               boolean conflictOfInterest, Instant createdAt, Instant publishedAt,
                                               Instant retractedAt, Instant updatedAt) {
        return new Recommendation(id, tastemakerId, targetType, targetId, note, sponsorship,
                status, conflictOfInterest, createdAt, publishedAt, retractedAt, updatedAt);
    }

    // ── Behaviours ────────────────────────────────────────────────────────────

    /**
     * @param conflictOfInterest snapshot ya calculado por el caller (el
     *                           agregado no conoce otros módulos, solo
     *                           registra el resultado del cálculo).
     */
    public void publish(boolean conflictOfInterest) {
        if (status == RecommendationStatus.PUBLISHED) {
            throw new InvalidRecommendationException("La recomendación ya está publicada");
        }
        if (status == RecommendationStatus.RETRACTED) {
            throw new InvalidRecommendationException("No se puede publicar una recomendación retirada");
        }
        this.status = RecommendationStatus.PUBLISHED;
        this.conflictOfInterest = conflictOfInterest;
        this.publishedAt = Instant.now();
        this.updatedAt = publishedAt;
    }

    public void retract() {
        if (status != RecommendationStatus.PUBLISHED) {
            throw new InvalidRecommendationException("Solo se puede retirar una recomendación publicada");
        }
        this.status = RecommendationStatus.RETRACTED;
        this.retractedAt = Instant.now();
        this.updatedAt = retractedAt;
    }

    // ── Validation ────────────────────────────────────────────────────────────

    private static String validateNote(String note) {
        if (note != null && note.length() > MAX_NOTE_LENGTH) {
            throw new InvalidRecommendationException("La nota no puede superar " + MAX_NOTE_LENGTH + " caracteres");
        }
        return (note == null || note.isBlank()) ? null : note.strip();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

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
