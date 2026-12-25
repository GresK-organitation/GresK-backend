package com.gresk.modules.contract.domain.model.valueobject;

/**
 * Lo que se anota en el registro de un contrato. Las que no escribe ningún caso de uso se conservan porque el registro no se borra y
 * puede haberlas en contratos antiguos.
 */
public enum AuditAction {
    CREATED,
    /** La copia de otro contrato; el original va en los datos. */
    CLONED,
    MARKED_SENT,
    SENT_BY_EMAIL,
    REOPENED,
    SIGNED,
    SIGNED_PDF_UPLOADED,
    ARCHIVED,
    CANCELLED,
    VERSION_CREATED,
    SHARE_LINK_GENERATED,
    SHARE_LINK_REVOKED,
    // Sin uso hoy
    UPDATED,
    PDF_GENERATED,
    SENT_FOR_SIGNATURE,
    ENVELOPE_DELIVERED,
    SIGNER_SIGNED,
    DECLINED,
    VOIDED
}
