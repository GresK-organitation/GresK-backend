package com.gresk.modules.contract.api;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/** Lo que otros módulos necesitan de los contratos. */
public interface ContractApi {

    /** El contrato que manda en cada evento: el último firmado o, si no hay, el último que se tocó. Sin contrato, no aparece. */
    Map<UUID, EventContractView> findMainByEvent(Collection<UUID> eventIds);

    /**
     * El contrato de una promotora, en cualquier estado.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException {@code CONTRACT_NOT_FOUND} si no existe o es de otra
     */
    ContractView getOwned(UUID contractId, UUID promoterId);

    /**
     * Enlace temporal para descargar el PDF firmado de un contrato.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException {@code CONTRACT_NOT_FOUND} si no existe o es de otra promotora, y
     *                                                             {@code SIGNED_PDF_NOT_FOUND} si no se ha subido
     */
    String getSignedPdfUrl(UUID contractId, UUID promoterId);
}
