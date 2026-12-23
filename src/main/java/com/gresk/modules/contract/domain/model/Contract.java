package com.gresk.modules.contract.domain.model;

import com.gresk.shared.domain.id.ContractId;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.share.Shareable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Contract implements Shareable {

    private final ContractId   id;
    private final PromoterId   promoterId;
    private final ContractType type;
    private final Instant      createdAt;

    private String               referenceNumber;
    private ContractStatus       status;
    private ContractParty        partyA;
    private ContractParty        partyB;
    private PerformanceDetails   performanceDetails;
    private FinancialTerms       financialTerms;
    private List<ContractClause> clauses;
    private String               jurisdiction;
    private String               contractCity;
    private LocalDate            contractDate;
    private UUID                 linkedEventId;
    private UUID                 linkedShowId;
    private LinkStatus           linkStatus = LinkStatus.UNASSIGNED;
    private ContractLayout       layout;
    private UUID                 linkedArtistId;
    private UUID                 linkedRiderId;
    private String               signedPdfAssetId;
    private String               shareToken;
    private Instant              updatedAt;
    private int                  currentVersionNumber;

    private Contract(ContractId id, PromoterId promoterId, ContractType type,
                     String referenceNumber, ContractStatus status,
                     ContractParty partyA, ContractParty partyB,
                     PerformanceDetails performanceDetails, FinancialTerms financialTerms,
                     List<ContractClause> clauses, String jurisdiction,
                     String contractCity, LocalDate contractDate,
                     UUID linkedEventId, UUID linkedArtistId, UUID linkedRiderId,
                     String signedPdfAssetId, String shareToken,
                     Instant createdAt, Instant updatedAt,
                     int currentVersionNumber) {
        this.id                 = id;
        this.promoterId         = promoterId;
        this.type               = type;
        this.referenceNumber    = referenceNumber;
        this.status             = status;
        this.partyA             = partyA;
        this.partyB             = partyB;
        this.performanceDetails = performanceDetails;
        this.financialTerms     = financialTerms;
        this.clauses            = clauses != null ? new ArrayList<>(clauses) : new ArrayList<>();
        this.jurisdiction       = jurisdiction;
        this.contractCity       = contractCity;
        this.contractDate       = contractDate;
        this.linkedEventId      = linkedEventId;
        this.linkedArtistId     = linkedArtistId;
        this.linkedRiderId      = linkedRiderId;
        this.signedPdfAssetId   = signedPdfAssetId;
        this.shareToken         = shareToken;
        this.createdAt          = createdAt;
        this.updatedAt          = updatedAt;
        this.currentVersionNumber      = currentVersionNumber == 0 ? 1 : currentVersionNumber;
    }

    // ── Factories ─────────────────────────────────────────────────────────────

    public static Contract create(ContractType type, PromoterId promoterId,
                                   ContractParty partyA, String referenceNumber) {
        Instant now = Instant.now();
        return new Contract(
                ContractId.generate(), promoterId, type,
                referenceNumber, ContractStatus.DRAFT,
                partyA, null, null, null,
                List.of(), null, null, null,
                null, null, null, null, null,
                now, now, 1
        );
    }

    /** Compatibilidad: reconstituye en versión 1. */
    public static Contract reconstitute(
            ContractId id, PromoterId promoterId, ContractType type,
            String referenceNumber, ContractStatus status,
            ContractParty partyA, ContractParty partyB,
            PerformanceDetails performanceDetails, FinancialTerms financialTerms,
            List<ContractClause> clauses, String jurisdiction,
            String contractCity, LocalDate contractDate,
            UUID linkedEventId, UUID linkedArtistId, UUID linkedRiderId,
            String signedPdfAssetId, String shareToken,
            Instant createdAt, Instant updatedAt) {
        return reconstitute(id, promoterId, type, referenceNumber, status, partyA, partyB,
                performanceDetails, financialTerms, clauses, jurisdiction, contractCity, contractDate,
                linkedEventId, linkedArtistId, linkedRiderId, signedPdfAssetId, shareToken,
                createdAt, updatedAt, 1);
    }

    public static Contract reconstitute(
            ContractId id, PromoterId promoterId, ContractType type,
            String referenceNumber, ContractStatus status,
            ContractParty partyA, ContractParty partyB,
            PerformanceDetails performanceDetails, FinancialTerms financialTerms,
            List<ContractClause> clauses, String jurisdiction,
            String contractCity, LocalDate contractDate,
            UUID linkedEventId, UUID linkedArtistId, UUID linkedRiderId,
            String signedPdfAssetId, String shareToken,
            Instant createdAt, Instant updatedAt,
                     int currentVersionNumber) {
        return new Contract(id, promoterId, type, referenceNumber, status,
                partyA, partyB, performanceDetails, financialTerms, clauses,
                jurisdiction, contractCity, contractDate,
                linkedEventId, linkedArtistId, linkedRiderId,
                signedPdfAssetId, shareToken, createdAt, updatedAt,
                currentVersionNumber);
    }

    // ── Status transitions ────────────────────────────────────────────────────

    public void send() {
        if (status != ContractStatus.DRAFT) {
            throw new InvalidContractStatusTransitionException(
                    "No se puede enviar un contrato en estado " + status);
        }
        this.status    = ContractStatus.SENT;
        this.updatedAt = Instant.now();
    }

    public void sign() {
        if (status != ContractStatus.SENT && status != ContractStatus.DELIVERED) {
            throw new InvalidContractStatusTransitionException(
                    "No se puede firmar un contrato en estado " + status);
        }
        this.status    = ContractStatus.SIGNED;
        this.updatedAt = Instant.now();
    }

    public void markDelivered() {
        if (status != ContractStatus.SENT) {
            throw new InvalidContractStatusTransitionException(
                    "No se puede marcar como entregado un contrato en estado " + status);
        }
        this.status    = ContractStatus.DELIVERED;
        this.updatedAt = Instant.now();
    }

    /** Anulación dirigida por el proveedor de firma (Signaturit/DocuSign), distinta de un cancel() manual. */
    public void voidContract() {
        if (status != ContractStatus.SENT && status != ContractStatus.DELIVERED) {
            throw new InvalidContractStatusTransitionException(
                    "No se puede anular un contrato en estado " + status);
        }
        this.status    = ContractStatus.VOIDED;
        this.updatedAt = Instant.now();
    }

    public void archive() {
        if (status != ContractStatus.SIGNED) {
            throw new InvalidContractStatusTransitionException(
                    "No se puede archivar un contrato en estado " + status);
        }
        this.status    = ContractStatus.ARCHIVED;
        this.updatedAt = Instant.now();
    }

    public void cancel() {
        if (status == ContractStatus.SIGNED || status == ContractStatus.ARCHIVED
                || status == ContractStatus.CANCELLED || status == ContractStatus.VOIDED) {
            throw new InvalidContractStatusTransitionException(
                    "No se puede cancelar un contrato en estado " + status);
        }
        this.status    = ContractStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    /**
     * Vuelve a borrador para corregir algo antes de firmar.
     */
    public void reopen() {
        if (status != ContractStatus.SENT && status != ContractStatus.DELIVERED) {
            throw new InvalidContractStatusTransitionException(
                    "Solo se puede volver a borrador un contrato pendiente de firma");
        }
        this.status    = ContractStatus.DRAFT;
        this.updatedAt = Instant.now();
    }

    /** El enlace repartido deja de funcionar; el siguiente será otro. */
    @Override
    public void revokeShareToken() {
        this.shareToken = null;
        this.updatedAt  = Instant.now();
    }

    // ── Aspecto ───────────────────────────────────────────────────────────────

    public Contract withLayout(ContractLayout layout) {
        guardEditable();
        this.layout    = layout;
        this.updatedAt = Instant.now();
        return this;
    }

    /** Solo para el mapper de persistencia y las copias. */
    public Contract restoreLayout(ContractLayout layout) {
        this.layout = layout;
        return this;
    }

    public ContractLayout getLayout() { return layout; }

    // ── Share token ───────────────────────────────────────────────────────────

    @Override
    public String generateShareToken() {
        if (shareToken == null) {
            shareToken = UUID.randomUUID().toString();
            updatedAt  = Instant.now();
        }
        return shareToken;
    }

    // ── Fluent setters ────────────────────────────────────────────────────────

    public Contract withPartyA(ContractParty partyA) {
        guardEditable();
        this.partyA    = partyA;
        this.updatedAt = Instant.now();
        return this;
    }

    public Contract withPartyB(ContractParty partyB) {
        guardEditable();
        this.partyB    = partyB;
        this.updatedAt = Instant.now();
        return this;
    }

    public Contract withPerformanceDetails(PerformanceDetails performanceDetails) {
        guardEditable();
        this.performanceDetails = performanceDetails;
        this.updatedAt          = Instant.now();
        return this;
    }

    public Contract withFinancialTerms(FinancialTerms financialTerms) {
        guardEditable();
        this.financialTerms = financialTerms;
        this.updatedAt      = Instant.now();
        return this;
    }

    public Contract withClauses(List<ContractClause> clauses) {
        guardEditable();
        this.clauses   = new ArrayList<>(clauses);
        this.updatedAt = Instant.now();
        return this;
    }

    public Contract withJurisdiction(String jurisdiction) {
        guardEditable();
        this.jurisdiction = jurisdiction;
        this.updatedAt    = Instant.now();
        return this;
    }

    public Contract withContractCity(String contractCity) {
        guardEditable();
        this.contractCity = contractCity;
        this.updatedAt    = Instant.now();
        return this;
    }

    public Contract withContractDate(LocalDate contractDate) {
        guardEditable();
        this.contractDate = contractDate;
        this.updatedAt    = Instant.now();
        return this;
    }

    public Contract withLinkedEventId(UUID linkedEventId) {
        guardEditable();
        this.linkedEventId = linkedEventId;
        if (linkedEventId != null) {
            this.linkStatus = LinkStatus.LINKED;
        } else if (linkedShowId == null && linkStatus == LinkStatus.LINKED) {
            this.linkStatus = LinkStatus.UNASSIGNED;
        }
        this.updatedAt = Instant.now();
        return this;
    }

    // Vincular, marcar general o desvincular es organización interna, no cambia el contenido del contrato:
    // se permite en cualquier estado (incluso firmado o cancelado) para poder vaciar la cola "Sin asignar".

    /** Vincula el contrato a una producción (y a su ficha pública si ya existe). */
    public Contract linkToShow(UUID showId, UUID eventId) {
        this.linkedShowId  = showId;
        this.linkedEventId = eventId;
        this.linkStatus    = LinkStatus.LINKED;
        this.updatedAt     = Instant.now();
        return this;
    }

    /** "No pertenece a ninguna producción": sale de la cola de pendientes. */
    public Contract markGeneral() {
        this.linkedShowId  = null;
        this.linkedEventId = null;
        this.linkStatus    = LinkStatus.GENERAL;
        this.updatedAt     = Instant.now();
        return this;
    }

    /** Quita el vínculo con producción y evento y vuelve a la cola de pendientes. */
    public Contract unlink() {
        this.linkedShowId  = null;
        this.linkedEventId = null;
        this.linkStatus    = LinkStatus.UNASSIGNED;
        this.updatedAt     = Instant.now();
        return this;
    }

    /** Solo para el mapper de persistencia: restaura el vínculo con la producción. */
    public Contract restoreLink(UUID showId, LinkStatus linkStatus) {
        this.linkedShowId = showId;
        this.linkStatus   = linkStatus == null ? LinkStatus.UNASSIGNED : linkStatus;
        return this;
    }

    public Contract withLinkedArtistId(UUID linkedArtistId) {
        guardEditable();
        this.linkedArtistId = linkedArtistId;
        this.updatedAt      = Instant.now();
        return this;
    }

    public Contract withLinkedRiderId(UUID linkedRiderId) {
        guardEditable();
        this.linkedRiderId = linkedRiderId;
        this.updatedAt     = Instant.now();
        return this;
    }

    public Contract withSignedPdfAssetId(String signedPdfAssetId) {
        this.signedPdfAssetId = signedPdfAssetId;
        this.updatedAt        = Instant.now();
        return this;
    }

    public int nextVersionNumber() {
        return currentVersionNumber + 1;
    }

    public void advanceVersion() {
        this.currentVersionNumber = nextVersionNumber();
        this.updatedAt            = Instant.now();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void guardEditable() {
        if (status != ContractStatus.DRAFT) {
            throw new InvalidContractStatusTransitionException(
                    "Solo se puede editar un contrato en borrador");
        }
    }

    public BigDecimal getFeeAmount() {
        return financialTerms != null ? financialTerms.feeAmount() : null;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public ContractId            getId()                  { return id; }
    public PromoterId            getPromoterId()          { return promoterId; }
    public ContractType          getType()                { return type; }
    public String                getReferenceNumber()     { return referenceNumber; }
    public ContractStatus        getStatus()              { return status; }
    public ContractParty         getPartyA()              { return partyA; }
    public ContractParty         getPartyB()              { return partyB; }
    public PerformanceDetails    getPerformanceDetails()  { return performanceDetails; }
    public FinancialTerms        getFinancialTerms()      { return financialTerms; }
    public List<ContractClause>  getClauses()             { return List.copyOf(clauses); }
    public String                getJurisdiction()        { return jurisdiction; }
    public String                getContractCity()        { return contractCity; }
    public LocalDate             getContractDate()        { return contractDate; }
    public UUID                  getLinkedEventId()       { return linkedEventId; }
    public UUID                  getLinkedShowId()        { return linkedShowId; }
    public LinkStatus            getLinkStatus()          { return linkStatus; }
    public UUID                  getLinkedArtistId()      { return linkedArtistId; }
    public UUID                  getLinkedRiderId()       { return linkedRiderId; }
    public String                getSignedPdfAssetId()    { return signedPdfAssetId; }
    @Override
    public String                getShareToken()          { return shareToken; }
    public Instant               getCreatedAt()           { return createdAt; }
    public Instant               getUpdatedAt()           { return updatedAt; }
    public int                   getCurrentVersionNumber()      { return currentVersionNumber; }
}
