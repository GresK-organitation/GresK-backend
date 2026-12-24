package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.model.valueobject.NegotiationChange;
import com.gresk.modules.email.domain.model.valueobject.NegotiationSnapshot;
import com.gresk.modules.email.domain.model.valueobject.NegotiationStatus;
import com.gresk.modules.email.domain.model.valueobject.NegotiationTerm;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * En qué punto está la negociación de un hilo de correos: resumen, condiciones que valen hoy, cómo han ido cambiando y qué queda abierto. Lo
 * escribe la IA con cada mensaje y se puede rehacer cuando se quiera.
 */
@Getter
public final class ThreadNegotiation {

    private final UUID id;
    private final PromoterId promoterId;
    private final String threadId;
    private final String subject;
    private final Instant createdAt;
    private String summary;
    private NegotiationStatus status;
    private List<NegotiationTerm> terms;
    private List<NegotiationChange> changes;
    private List<String> openPoints;
    private int messageCount;
    private UUID lastEmailId;
    private Instant lastEmailAt;
    private Instant updatedAt;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private ThreadNegotiation(UUID id, PromoterId promoterId, String threadId, String subject, Instant createdAt, String summary, NegotiationStatus status,
                              List<NegotiationTerm> terms, List<NegotiationChange> changes, List<String> openPoints, int messageCount, UUID lastEmailId,
                              Instant lastEmailAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.threadId = threadId;
        this.subject = subject;
        this.createdAt = createdAt;
        this.summary = summary;
        this.status = status;
        this.terms = List.copyOf(terms);
        this.changes = List.copyOf(changes);
        this.openPoints = List.copyOf(openPoints);
        this.messageCount = messageCount;
        this.lastEmailId = lastEmailId;
        this.lastEmailAt = lastEmailAt;
        this.updatedAt = updatedAt;
    }

    public static ThreadNegotiation start(PromoterId promoterId, String threadId, String subject) {
        Instant now = Instant.now();
        return reconstitute().id(UUID.randomUUID()).promoterId(promoterId).threadId(threadId).subject(subject).createdAt(now).updatedAt(now)
                .summary("").status(NegotiationStatus.UNKNOWN).terms(List.of()).changes(List.of()).openPoints(List.of()).build();
    }

    /** Las condiciones y los puntos abiertos se sustituyen; los cambios se suman a los que ya había, sin repetirlos y por fecha. */
    public void update(NegotiationSnapshot latest, EmailMessage lastEmail, int threadSize) {
        summary = latest.summary();
        status = latest.status();
        terms = List.copyOf(latest.terms());
        openPoints = List.copyOf(latest.openPoints());
        List<NegotiationChange> history = new ArrayList<>(changes);
        latest.changes().stream().filter(change -> history.stream().noneMatch(change::isSameChangeAs)).forEach(history::add);
        history.sort(Comparator.comparing(NegotiationChange::at, Comparator.nullsLast(Comparator.naturalOrder())));
        changes = List.copyOf(history);
        messageCount = threadSize;
        lastEmailId = lastEmail.getId().value();
        lastEmailAt = lastEmail.getReceivedAt();
        updatedAt = Instant.now();
    }

    public boolean isUpToDateWith(EmailMessage latest) {
        return latest.getId().value().equals(lastEmailId);
    }
}
