package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.exception.InvalidDraftReplyStatusException;
import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/** Respuesta que propone la IA. Nunca sale sola: la promotora la aprueba, la cambia o la descarta. */
@Getter
public final class EmailDraftReply {

    private final EmailDraftReplyId id;
    private final EmailMessageId emailId;
    private final PromoterId promoterId;
    private final String draftType;
    private final String subject;
    private final String body;
    private final Instant createdAt;
    private String editedBody;
    private DraftReplyStatus status;
    private Instant approvedAt;
    private Instant sentAt;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private EmailDraftReply(EmailDraftReplyId id, EmailMessageId emailId, PromoterId promoterId, String draftType, String subject, String body,
                            Instant createdAt, String editedBody, DraftReplyStatus status, Instant approvedAt, Instant sentAt) {
        this.id = id;
        this.emailId = emailId;
        this.promoterId = promoterId;
        this.draftType = draftType;
        this.subject = subject;
        this.body = body;
        this.createdAt = createdAt;
        this.editedBody = editedBody;
        this.status = status;
        this.approvedAt = approvedAt;
        this.sentAt = sentAt;
    }

    public static EmailDraftReply propose(EmailMessage email, EmailClassification type, String subject, String body) {
        return reconstitute().id(EmailDraftReplyId.generate()).emailId(email.getId()).promoterId(email.getPromoterId()).draftType(type.name())
                .subject(subject).body(body).createdAt(Instant.now()).status(DraftReplyStatus.PENDING_REVIEW).build();
    }

    public void edit(String newBody) {
        requireStatus(DraftReplyStatus.PENDING_REVIEW, "editar");
        if (newBody == null || newBody.isBlank()) throw new ValidationException("INVALID_EMAIL_REPLY", "El mensaje no puede estar vacío");
        editedBody = newBody;
    }

    /** Aprobado ya no se puede volver a aprobar: es lo que impide enviarlo dos veces. */
    public void approve(String finalBody) {
        requireStatus(DraftReplyStatus.PENDING_REVIEW, "aprobar");
        if (finalBody != null && !finalBody.isBlank()) editedBody = finalBody;
        status = DraftReplyStatus.APPROVED;
        approvedAt = Instant.now();
    }

    public void markSent() {
        requireStatus(DraftReplyStatus.APPROVED, "enviar");
        status = DraftReplyStatus.SENT;
        sentAt = Instant.now();
    }

    /** No ha llegado a salir: vuelve a esperar a la promotora, con lo que hubiera escrito. */
    public void returnToReview() {
        requireStatus(DraftReplyStatus.APPROVED, "devolver a revisión");
        status = DraftReplyStatus.PENDING_REVIEW;
        approvedAt = null;
    }

    public void discard() {
        requireStatus(DraftReplyStatus.PENDING_REVIEW, "descartar");
        status = DraftReplyStatus.DISCARDED;
    }

    /** Lo que se envía: el texto de la promotora si lo ha cambiado. */
    public String effectiveBody() {
        return editedBody != null && !editedBody.isBlank() ? editedBody : body;
    }

    public boolean isOwnedBy(PromoterId owner) {
        return promoterId.equals(owner);
    }

    private void requireStatus(DraftReplyStatus required, String action) {
        if (status != required) throw new InvalidDraftReplyStatusException("No se puede " + action + " este borrador: ya no está en ese paso.");
    }
}
