package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.EmailDirection;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;
import com.gresk.modules.email.domain.model.valueobject.ProcessingStatus;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Un correo del Gmail de una promotora, recibido o enviado.
 *
 * <p>Los recibidos se clasifican en segundo plano. {@link #startProcessing} reserva el correo para que no lo procesen dos a la vez; si quien lo
 * tenía muere a medias, la reserva caduca sola. Los enviados nacen ya procesados: solo completan la conversación.
 */
@Getter
public final class EmailMessage {

    /** Lo que puede durar una clasificación antes de darla por perdida. */
    public static final Duration PROCESSING_LEASE = Duration.ofMinutes(10);
    private static final Duration FIRST_RETRY = Duration.ofSeconds(60);

    private final EmailMessageId id;
    private final PromoterId promoterId;
    private final String externalMessageId;
    private final String externalThreadId;
    private final EmailDirection direction;
    private final EmailContent content;
    private final Instant receivedAt;
    private final Instant createdAt;
    private EmailLink link;
    private EmailClassification classification;
    private BigDecimal classificationConfidence;
    private ProcessingStatus processingStatus;
    private int processingAttempts;
    private Instant lastAttemptAt;
    /** Cuándo toca volver a intentarlo; null si no hay que hacerlo. */
    private Instant nextAttemptAt;
    private Instant processedAt;
    private ProcessingFailure lastError;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private EmailMessage(EmailMessageId id, PromoterId promoterId, String externalMessageId, String externalThreadId, EmailDirection direction,
                         EmailContent content, Instant receivedAt, Instant createdAt, EmailLink link, EmailClassification classification,
                         BigDecimal classificationConfidence, ProcessingStatus processingStatus, int processingAttempts, Instant lastAttemptAt,
                         Instant nextAttemptAt, Instant processedAt, ProcessingFailure lastError) {
        this.id = id;
        this.promoterId = promoterId;
        this.externalMessageId = externalMessageId;
        this.externalThreadId = externalThreadId;
        this.direction = direction;
        this.content = content;
        this.receivedAt = receivedAt;
        this.createdAt = createdAt;
        this.link = link;
        this.classification = classification;
        this.classificationConfidence = classificationConfidence;
        this.processingStatus = processingStatus;
        this.processingAttempts = processingAttempts;
        this.lastAttemptAt = lastAttemptAt;
        this.nextAttemptAt = nextAttemptAt;
        this.processedAt = processedAt;
        this.lastError = lastError;
    }

    public static EmailMessage receive(PromoterId promoterId, String externalMessageId, String externalThreadId, EmailContent content, Instant receivedAt) {
        return start(promoterId, externalMessageId, externalThreadId, content, receivedAt)
                .direction(EmailDirection.INBOUND).processingStatus(ProcessingStatus.PENDING).build();
    }

    /** Enviado por la promotora, desde GresK o desde su Gmail. No se clasifica. */
    public static EmailMessage sent(PromoterId promoterId, String externalMessageId, String externalThreadId, EmailContent content, Instant sentAt) {
        return start(promoterId, externalMessageId, externalThreadId, content, sentAt)
                .direction(EmailDirection.OUTBOUND).processingStatus(ProcessingStatus.DONE).processedAt(Instant.now()).build();
    }

    private static Reconstitution start(PromoterId promoterId, String externalMessageId, String externalThreadId, EmailContent content, Instant at) {
        return reconstitute().id(EmailMessageId.generate()).promoterId(promoterId).externalMessageId(externalMessageId)
                .externalThreadId(externalThreadId).content(content).receivedAt(at).createdAt(Instant.now()).link(EmailLink.unassigned());
    }

    public void assignTo(EmailLink newLink) {
        this.link = newLink;
    }

    /** @return false si ya está clasificado o lo está clasificando otro */
    public boolean startProcessing(Instant now) {
        if (processingStatus == ProcessingStatus.DONE || processingStatus == ProcessingStatus.DEAD_LETTER) return false;
        if (processingStatus == ProcessingStatus.PROCESSING && lastAttemptAt.plus(PROCESSING_LEASE).isAfter(now)) return false;
        processingStatus = ProcessingStatus.PROCESSING;
        processingAttempts++;
        lastAttemptAt = now;
        nextAttemptAt = null;
        return true;
    }

    public void completeProcessing(ClassificationResult result, Instant now) {
        classifyAs(result);
        processingStatus = ProcessingStatus.DONE;
        processedAt = now;
        lastError = null;
    }

    /** Vuelve a intentarse cada vez más tarde. Agotados los intentos, solo lo reactiva la promotora con {@link #retry}. */
    public void failProcessing(ProcessingFailure failure, int maxAttempts, Instant now) {
        lastError = failure;
        if (processingAttempts >= maxAttempts) {
            processingStatus = ProcessingStatus.DEAD_LETTER;
            return;
        }
        processingStatus = ProcessingStatus.FAILED;
        nextAttemptAt = now.plus(FIRST_RETRY.multipliedBy(1L << Math.max(0, processingAttempts - 1)));
    }

    /** Hoy no se puede, pero no es culpa del correo: se deja para más tarde sin gastar un intento. */
    public void postponeProcessing(ProcessingFailure reason, Instant until) {
        lastError = reason;
        processingStatus = ProcessingStatus.FAILED;
        processingAttempts = Math.max(0, processingAttempts - 1);
        nextAttemptAt = until;
    }

    /** Lo que se sabe de un correo que no se ha podido analizar entero: a la promotora le sirve mientras tanto. */
    public void classifyProvisionally(ClassificationResult best) {
        classifyAs(best);
    }

    /** La promotora pide otro intento de un correo que falló: los contadores vuelven a cero. */
    public void retry() {
        if (isOutbound() || (processingStatus != ProcessingStatus.FAILED && processingStatus != ProcessingStatus.DEAD_LETTER)) {
            throw new InvalidEmailStateException("Solo se puede reintentar un correo recibido cuya clasificación falló.");
        }
        processingStatus = ProcessingStatus.PENDING;
        processingAttempts = 0;
        lastAttemptAt = null;
        nextAttemptAt = null;
        lastError = null;
    }

    private void classifyAs(ClassificationResult result) {
        classification = result.classification();
        classificationConfidence = BigDecimal.valueOf(result.confidence()).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isOutbound() {
        return direction == EmailDirection.OUTBOUND;
    }

    public boolean isInThread() {
        return externalThreadId != null && !externalThreadId.isBlank();
    }

    public boolean isOwnedBy(PromoterId owner) {
        return promoterId.equals(owner);
    }

    /** A quién se contesta: a quien lo escribió o, si lo envió la promotora, a su primer destinatario. */
    public Optional<String> replyRecipient() {
        String recipient = isOutbound() && !content.toAddresses().isEmpty() ? content.toAddresses().getFirst() : content.fromAddress();
        return Optional.of(recipient).filter(address -> !address.isBlank() && !EmailContent.UNKNOWN_SENDER.equals(address));
    }
}
