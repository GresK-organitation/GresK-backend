package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.domain.model.Contract;

import java.util.UUID;

/** A qué producción pertenece un contrato. Es organización interna: se puede cambiar en cualquier estado. */
public interface AssignContractUseCase {

    /**
     * Lo pasa a una producción o a los contratos generales. Hay que indicar una de las dos cosas y solo una.
     *
     * @param showId {@code null} si es general
     */
    Contract assign(UUID contractId, UUID promoterId, UUID showId, boolean general);

    /** Le quita la producción y el evento: vuelve a estar pendiente de asignar. */
    Contract unassign(UUID contractId, UUID promoterId);
}
