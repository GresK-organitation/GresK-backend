package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.model.valueobject.RiderDiff;
import com.gresk.modules.email.domain.model.valueobject.RiderVersionSource;
import com.gresk.shared.domain.exception.ValidationException;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Una versión del rider de un evento. La que escribe la promotora vale desde el principio; la que la IA saca de un correo es una propuesta y no
 * es el rider del evento hasta que la promotora la confirma.
 */
@Getter
public final class EmailRiderVersion {

    private final EmailRiderVersionId id;
    private final UUID eventId;
    private final int versionNumber;
    private final EmailMessageId sourceEmailId;
    private final Map<String, Object> riderData;
    /** Qué cambia respecto a la versión anterior; null en la primera. */
    private final RiderDiff diffFromPrevious;
    private final RiderVersionSource createdBy;
    private final String notes;
    private final Instant createdAt;
    private Instant confirmedAt;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private EmailRiderVersion(EmailRiderVersionId id, UUID eventId, int versionNumber, EmailMessageId sourceEmailId, Map<String, Object> riderData,
                              RiderDiff diffFromPrevious, RiderVersionSource createdBy, String notes, Instant createdAt, Instant confirmedAt) {
        this.id = id;
        this.eventId = eventId;
        this.versionNumber = versionNumber;
        this.sourceEmailId = sourceEmailId;
        this.riderData = Collections.unmodifiableMap(new LinkedHashMap<>(riderData));
        this.diffFromPrevious = diffFromPrevious;
        this.createdBy = createdBy;
        this.notes = notes;
        this.createdAt = createdAt;
        this.confirmedAt = confirmedAt;
    }

    /** @param previous la última versión del evento, confirmada o no; null si es la primera */
    public static EmailRiderVersion proposedByAi(UUID eventId, EmailRiderVersion previous, Map<String, Object> riderData, EmailMessageId sourceEmailId) {
        return next(eventId, previous, riderData).createdBy(RiderVersionSource.AI).sourceEmailId(sourceEmailId).build();
    }

    public static EmailRiderVersion writtenByPromoter(UUID eventId, EmailRiderVersion previous, Map<String, Object> riderData, String notes) {
        if (riderData == null || riderData.isEmpty()) throw new ValidationException("INVALID_RIDER_DATA", "El rider no puede estar vacío");
        return next(eventId, previous, riderData).createdBy(RiderVersionSource.MANUAL).notes(notes).confirmedAt(Instant.now()).build();
    }

    private static Reconstitution next(UUID eventId, EmailRiderVersion previous, Map<String, Object> riderData) {
        return reconstitute().id(EmailRiderVersionId.generate()).eventId(eventId).riderData(riderData).createdAt(Instant.now())
                .versionNumber(previous == null ? 1 : previous.versionNumber + 1)
                .diffFromPrevious(previous == null ? null : RiderDiff.between(previous.riderData, riderData));
    }

    /** Confirmarla dos veces no cambia nada. */
    public void confirm() {
        if (confirmedAt == null) confirmedAt = Instant.now();
    }

    public boolean isConfirmed() {
        return confirmedAt != null;
    }
}
