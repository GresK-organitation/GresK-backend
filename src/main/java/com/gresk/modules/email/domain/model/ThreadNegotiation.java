package com.gresk.modules.email.domain.model;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Estado de la negociación de un hilo de emails: resumen, condiciones vigentes, historial de cambios
 * y puntos abiertos. Lo mantiene la IA con cada mensaje nuevo; es información derivada y se puede
 * regenerar en cualquier momento.
 */
public final class ThreadNegotiation {

    private final UUID      id;
    private final PromoterId promoterId;
    private final String    threadId;
    private final Instant   createdAt;

    private String            subject;
    private String            summary;
    private NegotiationStatus status;
    private List<NegotiationTerm>   terms;
    private List<NegotiationChange> changes;
    private List<String>            openPoints;
    private int     messageCount;
    private UUID    lastEmailId;
    private Instant lastEmailAt;
    private Instant updatedAt;

    private ThreadNegotiation(UUID id, PromoterId promoterId, String threadId, String subject, String summary,
                              NegotiationStatus status, List<NegotiationTerm> terms, List<NegotiationChange> changes,
                              List<String> openPoints, int messageCount, UUID lastEmailId, Instant lastEmailAt,
                              Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.threadId = threadId;
        this.subject = subject;
        this.summary = summary;
        this.status = status;
        this.terms = new ArrayList<>(terms);
        this.changes = new ArrayList<>(changes);
        this.openPoints = new ArrayList<>(openPoints);
        this.messageCount = messageCount;
        this.lastEmailId = lastEmailId;
        this.lastEmailAt = lastEmailAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ThreadNegotiation start(PromoterId promoterId, String threadId, String subject) {
        Instant now = Instant.now();
        return new ThreadNegotiation(UUID.randomUUID(), promoterId, threadId, subject, "",
                NegotiationStatus.UNKNOWN, List.of(), List.of(), List.of(), 0, null, null, now, now);
    }

    public static ThreadNegotiation reconstitute(UUID id, PromoterId promoterId, String threadId, String subject,
                                                 String summary, NegotiationStatus status,
                                                 List<NegotiationTerm> terms, List<NegotiationChange> changes,
                                                 List<String> openPoints, int messageCount, UUID lastEmailId,
                                                 Instant lastEmailAt, Instant createdAt, Instant updatedAt) {
        return new ThreadNegotiation(id, promoterId, threadId, subject, summary, status, terms, changes,
                openPoints, messageCount, lastEmailId, lastEmailAt, createdAt, updatedAt);
    }

    /**
     * Aplica un nuevo análisis. Las condiciones vigentes se sustituyen por las del análisis; los cambios
     * se acumulan en el historial sin repetir los ya registrados.
     */
    public void apply(String newSummary, NegotiationStatus newStatus, List<NegotiationTerm> newTerms,
                      List<NegotiationChange> newChanges, List<String> newOpenPoints,
                      int messageCount, UUID lastEmailId, Instant lastEmailAt) {
        this.summary = newSummary;
        this.status = newStatus;
        this.terms = new ArrayList<>(newTerms);
        this.openPoints = new ArrayList<>(newOpenPoints);
        for (NegotiationChange c : newChanges) {
            boolean known = changes.stream().anyMatch(old -> old.termKey().equals(c.termKey())
                    && java.util.Objects.equals(old.from(), c.from())
                    && java.util.Objects.equals(old.to(), c.to()));
            if (!known) changes.add(c);
        }
        changes.sort(java.util.Comparator.comparing(NegotiationChange::at,
                java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
        this.messageCount = messageCount;
        this.lastEmailId = lastEmailId;
        this.lastEmailAt = lastEmailAt;
        this.updatedAt = Instant.now();
    }

    public boolean isUpToDateWith(UUID latestEmailId) {
        return lastEmailId != null && lastEmailId.equals(latestEmailId);
    }

    public UUID getId()                         { return id; }
    public PromoterId getPromoterId()           { return promoterId; }
    public String getThreadId()                 { return threadId; }
    public String getSubject()                  { return subject; }
    public String getSummary()                  { return summary; }
    public NegotiationStatus getStatus()        { return status; }
    public List<NegotiationTerm> getTerms()     { return List.copyOf(terms); }
    public List<NegotiationChange> getChanges() { return List.copyOf(changes); }
    public List<String> getOpenPoints()         { return List.copyOf(openPoints); }
    public int getMessageCount()                { return messageCount; }
    public UUID getLastEmailId()                { return lastEmailId; }
    public Instant getLastEmailAt()             { return lastEmailAt; }
    public Instant getCreatedAt()               { return createdAt; }
    public Instant getUpdatedAt()               { return updatedAt; }
}
