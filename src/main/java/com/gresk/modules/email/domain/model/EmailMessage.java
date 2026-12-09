package com.gresk.modules.email.domain.model;

import com.gresk.shared.domain.LinkStatus;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Correo entrante sincronizado desde Gmail (aggregate root).
 * La clasificación y extracción de entidades se rellenan en fases
 * posteriores del pipeline (Issues #2-#3 del EIE).
 */
public final class EmailMessage {

    private final EmailMessageId id;
    private final PromoterId     promoterId;
    private final String         externalMessageId;
    private final Instant        receivedAt;
    private final Instant        createdAt;

    private UUID                eventId;
    private UUID                showId;
    private LinkStatus          linkStatus = LinkStatus.UNASSIGNED;
    private String              externalThreadId;
    private String              fromAddress;
    private String              fromName;
    private List<String>        toAddresses;
    private String              subject;
    private String              bodyText;
    private String              bodyHtml;
    private String              rawHeadersJson;
    private EmailClassification classification;
    private BigDecimal          classificationConfidence;
    private ProcessingStatus    processingStatus;
    private int                 processingAttempts;
    private Instant             lastAttemptAt;
    private Instant             processedAt;
    private EmailDirection      direction = EmailDirection.INBOUND;
    private String              lastError;
    private List<String>        attachmentNames = new ArrayList<>();

    private EmailMessage(EmailMessageId id, PromoterId promoterId, UUID eventId,
                         String externalMessageId, String externalThreadId,
                         String fromAddress, String fromName, List<String> toAddresses,
                         String subject, String bodyText, String bodyHtml, String rawHeadersJson,
                         EmailClassification classification, BigDecimal classificationConfidence,
                         ProcessingStatus processingStatus, int processingAttempts,
                         Instant lastAttemptAt, Instant processedAt,
                         Instant receivedAt, Instant createdAt) {
        this.id                       = id;
        this.promoterId               = promoterId;
        this.eventId                  = eventId;
        this.externalMessageId        = externalMessageId;
        this.externalThreadId         = externalThreadId;
        this.fromAddress              = fromAddress;
        this.fromName                 = fromName;
        this.toAddresses              = toAddresses != null ? new ArrayList<>(toAddresses) : new ArrayList<>();
        this.subject                  = subject;
        this.bodyText                 = bodyText;
        this.bodyHtml                 = bodyHtml;
        this.rawHeadersJson           = rawHeadersJson;
        this.classification           = classification;
        this.classificationConfidence = classificationConfidence;
        this.processingStatus         = processingStatus;
        this.processingAttempts       = processingAttempts;
        this.lastAttemptAt            = lastAttemptAt;
        this.processedAt              = processedAt;
        this.receivedAt               = receivedAt;
        this.createdAt                = createdAt;
    }

    // ── Factories ─────────────────────────────────────────────────────────────

    /** Correo recién ingerido: entra al pipeline en estado PENDING. */
    public static EmailMessage receive(PromoterId promoterId, String externalMessageId,
                                       String externalThreadId, String fromAddress, String fromName,
                                       List<String> toAddresses, String subject,
                                       String bodyText, String bodyHtml, String rawHeadersJson,
                                       Instant receivedAt) {
        return new EmailMessage(
                EmailMessageId.generate(), promoterId, null,
                externalMessageId, externalThreadId,
                fromAddress, fromName, toAddresses,
                subject, bodyText, bodyHtml, rawHeadersJson,
                null, null,
                ProcessingStatus.PENDING, 0,
                null, null,
                receivedAt, Instant.now()
        );
    }

    /**
     * Correo enviado por la promotora (desde la app o desde su Gmail). No entra al pipeline de IA:
     * nace procesado y sin clasificar, solo para completar la conversación del hilo.
     */
    public static EmailMessage sent(PromoterId promoterId, String externalMessageId,
                                    String externalThreadId, String fromAddress, String fromName,
                                    List<String> toAddresses, String subject,
                                    String bodyText, String bodyHtml, String rawHeadersJson,
                                    Instant sentAt) {
        EmailMessage message = new EmailMessage(
                EmailMessageId.generate(), promoterId, null,
                externalMessageId, externalThreadId,
                fromAddress, fromName, toAddresses,
                subject, bodyText, bodyHtml, rawHeadersJson,
                null, null,
                ProcessingStatus.DONE, 0,
                null, Instant.now(),
                sentAt, Instant.now());
        message.direction = EmailDirection.OUTBOUND;
        return message;
    }

    public static EmailMessage reconstitute(
            EmailMessageId id, PromoterId promoterId, UUID eventId,
            String externalMessageId, String externalThreadId,
            String fromAddress, String fromName, List<String> toAddresses,
            String subject, String bodyText, String bodyHtml, String rawHeadersJson,
            EmailClassification classification, BigDecimal classificationConfidence,
            ProcessingStatus processingStatus, int processingAttempts,
            Instant lastAttemptAt, Instant processedAt,
            Instant receivedAt, Instant createdAt) {
        return new EmailMessage(id, promoterId, eventId,
                externalMessageId, externalThreadId,
                fromAddress, fromName, toAddresses,
                subject, bodyText, bodyHtml, rawHeadersJson,
                classification, classificationConfidence,
                processingStatus, processingAttempts,
                lastAttemptAt, processedAt,
                receivedAt, createdAt);
    }

    // ── Transiciones del pipeline ─────────────────────────────────────────────

    public void linkToEvent(UUID eventId) {
        this.eventId    = eventId;
        this.linkStatus = LinkStatus.LINKED;
    }

    /** Vincula el correo a una producción (y a su ficha pública si ya existe). */
    public void linkToShow(UUID showId, UUID linkedEventId) {
        this.showId     = showId;
        this.eventId    = linkedEventId;
        this.linkStatus = LinkStatus.LINKED;
    }

    /** "No pertenece a ninguna producción": sale de la cola de pendientes. */
    public void markGeneral() {
        this.showId     = null;
        this.eventId    = null;
        this.linkStatus = LinkStatus.GENERAL;
    }

    /** Quita el vínculo y vuelve a la cola de pendientes. */
    public void unlink() {
        this.showId     = null;
        this.eventId    = null;
        this.linkStatus = LinkStatus.UNASSIGNED;
    }

    /** Solo para el mapper de persistencia: restaura el vínculo con la producción. */
    public void restoreLink(UUID showId, LinkStatus linkStatus) {
        this.showId     = showId;
        this.linkStatus = linkStatus == null ? LinkStatus.UNASSIGNED : linkStatus;
    }

    /** El worker toma el correo: cuenta el intento y lo marca en curso. */
    public void markProcessing() {
        this.processingStatus = ProcessingStatus.PROCESSING;
        this.processingAttempts++;
        this.lastAttemptAt = Instant.now();
    }

    public void completeProcessing(ClassificationResult result) {
        this.classification           = result.classification();
        this.classificationConfidence = BigDecimal.valueOf(result.confidence())
                                                  .setScale(2, RoundingMode.HALF_UP);
        this.processingStatus = ProcessingStatus.DONE;
        this.processedAt      = Instant.now();
        this.lastError        = null;
    }

    /** Marca el intento como fallido; pasa a DEAD_LETTER si se agotaron los reintentos. */
    public void markFailed(int maxAttempts) {
        this.processingStatus = processingAttempts >= maxAttempts
                ? ProcessingStatus.DEAD_LETTER
                : ProcessingStatus.FAILED;
    }

    /** Igual que {@link #markFailed(int)}, guardando el motivo para mostrarlo en la revisión. */
    public void markFailed(int maxAttempts, String reason) {
        markFailed(maxAttempts);
        this.lastError = reason == null ? null
                : (reason.length() > 1000 ? reason.substring(0, 1000) : reason);
    }

    /**
     * Reintento manual de un correo que falló o agotó los reintentos: vuelve a PENDING con los
     * contadores a cero. Un correo ya procesado o en curso no se puede reprocesar.
     */
    public void resetForReprocessing() {
        if (processingStatus != ProcessingStatus.FAILED
                && processingStatus != ProcessingStatus.DEAD_LETTER) {
            throw new IllegalStateException(
                    "Only FAILED or DEAD_LETTER emails can be reprocessed (was " + processingStatus + ")");
        }
        if (direction == EmailDirection.OUTBOUND) {
            throw new IllegalStateException("Outbound emails are not processed");
        }
        this.processingStatus   = ProcessingStatus.PENDING;
        this.processingAttempts = 0;
        this.lastAttemptAt      = null;
        this.lastError          = null;
    }

    /** Nombres de los adjuntos (solo metadatos): señal para los clasificadores aunque el cuerpo esté vacío. */
    public void declareAttachmentNames(List<String> names) {
        this.attachmentNames = names == null ? new ArrayList<>() : new ArrayList<>(names);
    }

    /** Solo para el mapper de persistencia: restaura sentido y último error. */
    public void restoreMeta(EmailDirection direction, String lastError) {
        this.direction = direction == null ? EmailDirection.INBOUND : direction;
        this.lastError = lastError;
    }

    /** Descarta el correo definitivamente: no se reintentará más. */
    public void markDeadLetter() {
        this.processingStatus = ProcessingStatus.DEAD_LETTER;
    }

    public boolean isProcessed() {
        return processingStatus == ProcessingStatus.DONE;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public EmailMessageId getId()                         { return id; }
    public PromoterId getPromoterId()                     { return promoterId; }
    public UUID getEventId()                              { return eventId; }
    public UUID getShowId()                               { return showId; }
    public LinkStatus getLinkStatus()                     { return linkStatus; }
    public String getExternalMessageId()                  { return externalMessageId; }
    public String getExternalThreadId()                   { return externalThreadId; }
    public String getFromAddress()                        { return fromAddress; }
    public String getFromName()                           { return fromName; }
    public List<String> getToAddresses()                  { return List.copyOf(toAddresses); }
    public String getSubject()                            { return subject; }
    public String getBodyText()                           { return bodyText; }
    public String getBodyHtml()                           { return bodyHtml; }
    public String getRawHeadersJson()                     { return rawHeadersJson; }
    public EmailClassification getClassification()        { return classification; }
    public BigDecimal getClassificationConfidence()       { return classificationConfidence; }
    public ProcessingStatus getProcessingStatus()         { return processingStatus; }
    public int getProcessingAttempts()                    { return processingAttempts; }
    public Instant getLastAttemptAt()                     { return lastAttemptAt; }
    public Instant getProcessedAt()                       { return processedAt; }
    public Instant getReceivedAt()                        { return receivedAt; }
    public Instant getCreatedAt()                         { return createdAt; }
    public EmailDirection getDirection()                  { return direction; }
    public String getLastError()                          { return lastError; }
    public List<String> getAttachmentNames()              { return List.copyOf(attachmentNames); }
    public boolean isOutbound()                           { return direction == EmailDirection.OUTBOUND; }
}
