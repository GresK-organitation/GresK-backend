package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.share.Shareable;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Un contrato de la promotora con un artista, una agencia u otra empresa. Su contenido solo cambia en borrador; a qué producción
 * pertenece es organización interna y se puede cambiar siempre.
 */
@Getter
public final class Contract implements Shareable {

    private static final String SIGNED_PDF_FOLDER = "signed-contracts/";

    private final ContractId id;
    private final PromoterId promoterId;
    private final ContractType type;
    /** El número que ve la gente, como {@code GRK-2026-001}. Único por promotora. */
    private final String referenceNumber;
    private final Instant createdAt;
    private ContractStatus status;
    private ContractTerms terms;
    /** {@code null} en los contratos anteriores a que se pudiera elegir. */
    private ContractLayout layout;
    private ContractLinks links;
    /** Dónde está guardado el PDF firmado; {@code null} si no se ha subido. */
    private String signedPdfKey;
    private String shareToken;
    /** La última versión guardada. Un contrato nuevo está en la 1. */
    private int versionNumber;
    private Instant updatedAt;

    private Contract(ContractId id, PromoterId promoterId, ContractType type, String referenceNumber, ContractStatus status,
                     ContractTerms terms, ContractLayout layout, ContractLinks links, String signedPdfKey, String shareToken,
                     int versionNumber, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.type = type;
        this.referenceNumber = referenceNumber;
        this.status = status;
        this.terms = terms;
        this.layout = layout;
        this.links = links;
        this.signedPdfKey = signedPdfKey;
        this.shareToken = shareToken;
        this.versionNumber = versionNumber;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Contract create(PromoterId promoterId, ContractType type, String referenceNumber, ContractTerms terms,
                                  ContractLayout layout, ContractLinks links) {
        Instant now = Instant.now();
        return new Contract(ContractId.generate(), promoterId, type, referenceNumber, ContractStatus.DRAFT, terms, layout, links,
                null, null, 1, now, now);
    }

    public static Contract reconstitute(ContractId id, PromoterId promoterId, ContractType type, String referenceNumber,
                                        ContractStatus status, ContractTerms terms, ContractLayout layout, ContractLinks links,
                                        String signedPdfKey, String shareToken, int versionNumber, Instant createdAt, Instant updatedAt) {
        return new Contract(id, promoterId, type, referenceNumber, status, terms, layout, links, signedPdfKey, shareToken,
                versionNumber, createdAt, updatedAt);
    }

    /** Un borrador nuevo con el mismo contenido y los mismos vínculos, sin firma ni enlace. */
    public Contract copy(String referenceNumber) {
        return create(promoterId, type, referenceNumber, terms, layout, links);
    }

    // ── Contenido ────────────────────────────────────────────────────────────

    public void edit(ContractTerms terms) {
        requireDraft();
        this.terms = terms;
        touch();
    }

    public void design(ContractLayout layout) {
        requireDraft();
        this.layout = layout;
        touch();
    }

    /** Guarda cómo está ahora y pasa a la versión siguiente. */
    public ContractVersion saveVersion(String changeSummary, String author) {
        versionNumber++;
        touch();
        return ContractVersion.of(id, versionNumber, terms, changeSummary, author);
    }

    // ── Estados y firma ──────────────────────────────────────────────────────

    /** Deja de ser un borrador y espera la firma. */
    public void send() {
        become(ContractStatus.SENT, "enviar");
    }

    /** El destinatario lo ha recibido. Lo dirá el proveedor de firma electrónica cuando lo haya. */
    public void markDelivered() {
        become(ContractStatus.DELIVERED, "dar por entregado");
    }

    public void sign() {
        become(ContractStatus.SIGNED, "firmar");
    }

    /** Lo anula el proveedor de firma electrónica cuando lo haya; {@link #cancel()} es la decisión de la promotora. */
    public void voidSignature() {
        become(ContractStatus.VOIDED, "anular");
    }

    public void archive() {
        become(ContractStatus.ARCHIVED, "archivar");
    }

    public void cancel() {
        become(ContractStatus.CANCELLED, "cancelar");
    }

    /** Vuelve a borrador para corregir algo antes de la firma. */
    public void reopen() {
        become(ContractStatus.DRAFT, "volver a borrador");
    }

    /** El PDF firmado se sube cuando se espera la firma, o después para cambiarlo por otro. */
    public void requireAcceptsSignedPdf() {
        if (!status.isPendingSignature() && !status.hasSignature()) {
            throw new InvalidContractStatusTransitionException(
                    "Marca antes el contrato como enviado: el PDF firmado se sube cuando está pendiente de firma o firmado");
        }
    }

    /** Dónde guardar un PDF firmado nuevo. Cada subida va a un sitio distinto. */
    public String newSignedPdfKey() {
        return SIGNED_PDF_FOLDER + promoterId + "/" + id + "/" + UUID.randomUUID() + ".pdf";
    }

    public void attachSignedPdf(String key) {
        if (!status.hasSignature()) throw new InvalidContractStatusTransitionException("El contrato aún no está firmado");
        this.signedPdfKey = key;
        touch();
    }

    /** Los contratos de prueba más antiguos guardan aquí un identificador que no es de ningún fichero: no cuenta. */
    public boolean hasSignedPdf() {
        return signedPdfKey != null && signedPdfKey.startsWith(SIGNED_PDF_FOLDER);
    }

    // ── Vínculos ─────────────────────────────────────────────────────────────

    /** Cambia con qué evento, artista y rider se redacta: es parte del contenido. */
    public void link(ContractLinks links) {
        requireDraft();
        this.links = links;
        touch();
    }

    /** Lo pasa a una producción, a los contratos generales o a los pendientes de asignar. Vale en cualquier estado. */
    public void assign(ContractLinks links) {
        this.links = links;
        touch();
    }

    // ── Enlace público ───────────────────────────────────────────────────────

    @Override
    public String generateShareToken() {
        if (shareToken == null) {
            shareToken = UUID.randomUUID().toString();
            touch();
        }
        return shareToken;
    }

    @Override
    public void revokeShareToken() {
        this.shareToken = null;
        touch();
    }

    private void become(ContractStatus next, String verb) {
        if (!status.canBecome(next)) {
            throw new InvalidContractStatusTransitionException("No se puede " + verb + " un contrato " + status.label());
        }
        this.status = next;
        touch();
    }

    private void requireDraft() {
        if (status != ContractStatus.DRAFT) {
            throw new InvalidContractStatusTransitionException("Solo se puede editar un contrato en borrador");
        }
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }
}
