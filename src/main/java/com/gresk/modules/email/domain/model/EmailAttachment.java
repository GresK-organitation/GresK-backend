package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import com.gresk.modules.email.domain.model.valueobject.AttachmentReviewStatus;
import com.gresk.modules.email.domain.model.valueobject.ReceivedFile;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/** Fichero de un correo. Lo que es y a quién se le da por bueno lo decide la promotora; uno bloqueado por seguridad no se puede abrir. */
@Getter
public final class EmailAttachment {

    private final EmailAttachmentId id;
    private final EmailMessageId emailId;
    private final PromoterId promoterId;
    private final String partId;
    private final String filename;
    private final String mimeType;
    private final long sizeBytes;
    private final String sha256;
    /** Vacía si está bloqueado: el fichero no se ha guardado. */
    private final String storageKey;
    private final String blockReason;
    private final Instant createdAt;
    private AttachmentKind kind;
    private AttachmentReviewStatus reviewStatus;
    private Instant reviewedAt;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private EmailAttachment(EmailAttachmentId id, EmailMessageId emailId, PromoterId promoterId, String partId, String filename, String mimeType,
                            long sizeBytes, String sha256, String storageKey, String blockReason, Instant createdAt, AttachmentKind kind,
                            AttachmentReviewStatus reviewStatus, Instant reviewedAt) {
        this.id = id;
        this.emailId = emailId;
        this.promoterId = promoterId;
        this.partId = partId;
        this.filename = filename;
        this.mimeType = mimeType;
        this.sizeBytes = sizeBytes;
        this.sha256 = sha256;
        this.storageKey = storageKey;
        this.blockReason = blockReason;
        this.createdAt = createdAt;
        this.kind = kind;
        this.reviewStatus = reviewStatus;
        this.reviewedAt = reviewedAt;
    }

    /** Guardado y a la espera de que la promotora lo mire. */
    public static EmailAttachment receive(EmailAttachmentId id, EmailMessage email, ReceivedFile file, String storageKey, AttachmentKind kind) {
        return start(id, email, file).storageKey(storageKey).kind(kind).reviewStatus(AttachmentReviewStatus.PENDING_REVIEW).build();
    }

    /** No se guarda: solo queda constancia de que llegó y de por qué no se admite. */
    public static EmailAttachment blocked(EmailMessage email, ReceivedFile file, String reason) {
        return start(EmailAttachmentId.generate(), email, file).storageKey("").kind(AttachmentKind.OTRO).blockReason(reason)
                .reviewStatus(AttachmentReviewStatus.BLOCKED).build();
    }

    private static Reconstitution start(EmailAttachmentId id, EmailMessage email, ReceivedFile file) {
        return reconstitute().id(id).emailId(email.getId()).promoterId(email.getPromoterId()).partId(file.partId()).filename(file.filename())
                .mimeType(file.mimeType()).sizeBytes(file.sizeBytes()).sha256(file.sha256()).createdAt(Instant.now());
    }

    /** @param correctedKind lo que es de verdad; null si se acertó al proponerlo */
    public void accept(AttachmentKind correctedKind) {
        requireNotBlocked();
        if (correctedKind != null) kind = correctedKind;
        reviewStatus = AttachmentReviewStatus.ACCEPTED;
        reviewedAt = Instant.now();
    }

    public void reject() {
        requireNotBlocked();
        reviewStatus = AttachmentReviewStatus.REJECTED;
        reviewedAt = Instant.now();
    }

    public void requireNotBlocked() {
        if (isBlocked()) throw new InvalidEmailStateException("El adjunto está bloqueado por seguridad: " + blockReason);
    }

    public boolean isBlocked() {
        return reviewStatus == AttachmentReviewStatus.BLOCKED;
    }

    public boolean isOwnedBy(PromoterId owner) {
        return promoterId.equals(owner);
    }
}
