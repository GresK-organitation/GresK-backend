package com.gresk.modules.contract.domain.model;

/**
 * Por dónde va un contrato. Se firma fuera de la aplicación, así que estos estados son también los de su firma.
 *
 * <pre>
 * DRAFT → SENT → (DELIVERED) → SIGNED → ARCHIVED
 * </pre>
 *
 * Mientras no está firmado se puede cancelar, y uno enviado puede volver a borrador. {@code DELIVERED} y {@code VOIDED} son para
 * cuando haya un proveedor de firma electrónica que avise de que el sobre se ha entregado o se ha anulado: hoy nadie los pone.
 */
public enum ContractStatus {

    DRAFT("en borrador"),
    SENT("enviado"),
    DELIVERED("entregado"),
    SIGNED("firmado"),
    ARCHIVED("archivado"),
    CANCELLED("cancelado"),
    VOIDED("anulado");

    private final String label;

    ContractStatus(String label) {
        this.label = label;
    }

    /** Cómo se dice en una frase: «un contrato firmado». */
    public String label() {
        return label;
    }

    public boolean canBecome(ContractStatus next) {
        return switch (this) {
            case DRAFT -> next == SENT || next == CANCELLED;
            case SENT -> next == DELIVERED || next == SIGNED || next == VOIDED || next == CANCELLED || next == DRAFT;
            case DELIVERED -> next == SIGNED || next == VOIDED || next == CANCELLED || next == DRAFT;
            case SIGNED -> next == ARCHIVED;
            case ARCHIVED, CANCELLED, VOIDED -> false;
        };
    }

    /** Enviado y a falta de la firma. */
    public boolean isPendingSignature() {
        return this == SENT || this == DELIVERED;
    }

    /** Firmado, esté archivado o no. */
    public boolean hasSignature() {
        return this == SIGNED || this == ARCHIVED;
    }

    /** Si se puede enseñar con el enlace público: ni un borrador ni uno que ya no vale. */
    public boolean isPublic() {
        return isPendingSignature() || hasSignature();
    }

    public boolean isWithdrawn() {
        return this == CANCELLED || this == VOIDED;
    }
}
