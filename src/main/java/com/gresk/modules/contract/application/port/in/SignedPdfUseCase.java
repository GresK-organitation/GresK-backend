package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;

import java.util.UUID;

/** El PDF que han firmado las dos partes, por fuera de la aplicación. */
public interface SignedPdfUseCase {

    /** Lo guarda y, si se esperaba la firma, marca el contrato como firmado. Si ya había uno, lo sustituye. */
    Contract upload(UUID contractId, UUID promoterId, byte[] content);

    /** Enlace temporal para descargarlo. */
    String downloadUrl(UUID contractId, UUID promoterId);
}
