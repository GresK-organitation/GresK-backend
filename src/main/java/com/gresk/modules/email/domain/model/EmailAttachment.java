package com.gresk.modules.email.domain.model;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.time.Instant;

/**
 * Fichero adjunto a un email, guardado en almacenamiento externo. Nace PENDING_REVIEW: la
 * promotora lo valida (o rechaza) antes de que cuente como documento de la producción.
 */
public final class EmailAttachment {

    private final EmailAttachmentId id;
    private final EmailMessageId    emailId;
    private final PromoterId        promoterId;
    private final String            partId;
    private final String            filename;
    private final String            mimeType;
    private final long              sizeBytes;
    private final String            sha256;
    private final String            storageKey;
    private final Instant           createdAt;

    private AttachmentKind         kind;
    private AttachmentReviewStatus reviewStatus;
    private Instant                reviewedAt;
    private String                 blockReason;

    private EmailAttachment(EmailAttachmentId id, EmailMessageId emailId, PromoterId promoterId,
                            String partId, String filename, String mimeType, long sizeBytes,
                            String sha256, String storageKey, AttachmentKind kind,
                            AttachmentReviewStatus reviewStatus, Instant reviewedAt, String blockReason,
                            Instant createdAt) {
        this.id           = id;
        this.emailId      = emailId;
        this.promoterId   = promoterId;
        this.partId       = partId;
        this.filename     = filename;
        this.mimeType     = mimeType;
        this.sizeBytes    = sizeBytes;
        this.sha256       = sha256;
        this.storageKey   = storageKey;
        this.kind         = kind;
        this.reviewStatus = reviewStatus;
        this.reviewedAt   = reviewedAt;
        this.blockReason  = blockReason;
        this.createdAt    = createdAt;
    }

    public static EmailAttachment receive(EmailAttachmentId id, EmailMessageId emailId, PromoterId promoterId,
                                          String partId, String filename, String mimeType, long sizeBytes,
                                          String sha256, String storageKey, AttachmentKind kind) {
        return new EmailAttachment(id, emailId, promoterId, partId, filename, mimeType, sizeBytes,
                sha256, storageKey, kind, AttachmentReviewStatus.PENDING_REVIEW, null, null, Instant.now());
    }

    /** Adjunto que no se guarda por seguridad: queda registrado con el motivo, sin fichero. */
    public static EmailAttachment blocked(EmailAttachmentId id, EmailMessageId emailId, PromoterId promoterId,
                                          String partId, String filename, String mimeType, long sizeBytes,
                                          String sha256, String reason) {
        return new EmailAttachment(id, emailId, promoterId, partId, filename, mimeType, sizeBytes,
                sha256, "", AttachmentKind.OTRO, AttachmentReviewStatus.BLOCKED, null, reason, Instant.now());
    }

    public static EmailAttachment reconstitute(EmailAttachmentId id, EmailMessageId emailId, PromoterId promoterId,
                                               String partId, String filename, String mimeType, long sizeBytes,
                                               String sha256, String storageKey, AttachmentKind kind,
                                               AttachmentReviewStatus reviewStatus, Instant reviewedAt,
                                               String blockReason, Instant createdAt) {
        return new EmailAttachment(id, emailId, promoterId, partId, filename, mimeType, sizeBytes,
                sha256, storageKey, kind, reviewStatus, reviewedAt, blockReason, createdAt);
    }

    /** La promotora da por bueno el documento; puede corregir el tipo detectado. */
    public void accept(AttachmentKind correctedKind) {
        ensureNotBlocked();
        if (correctedKind != null) this.kind = correctedKind;
        this.reviewStatus = AttachmentReviewStatus.ACCEPTED;
        this.reviewedAt   = Instant.now();
    }

    public void reject() {
        ensureNotBlocked();
        this.reviewStatus = AttachmentReviewStatus.REJECTED;
        this.reviewedAt   = Instant.now();
    }

    public boolean isBlocked() {
        return reviewStatus == AttachmentReviewStatus.BLOCKED;
    }

    private void ensureNotBlocked() {
        if (isBlocked()) {
            throw new com.gresk.modules.email.domain.exception.InvalidEmailStateException(
                    "El adjunto está bloqueado por seguridad: " + blockReason);
        }
    }

    public boolean isOwnedBy(PromoterId promoterId) {
        return this.promoterId.equals(promoterId);
    }

    public EmailAttachmentId getId()              { return id; }
    public EmailMessageId getEmailId()            { return emailId; }
    public PromoterId getPromoterId()             { return promoterId; }
    public String getPartId()                     { return partId; }
    public String getFilename()                   { return filename; }
    public String getMimeType()                   { return mimeType; }
    public long getSizeBytes()                    { return sizeBytes; }
    public String getSha256()                     { return sha256; }
    public String getStorageKey()                 { return storageKey; }
    public AttachmentKind getKind()               { return kind; }
    public AttachmentReviewStatus getReviewStatus() { return reviewStatus; }
    public Instant getReviewedAt()                { return reviewedAt; }
    public String getBlockReason()                { return blockReason; }
    public Instant getCreatedAt()                 { return createdAt; }
}
