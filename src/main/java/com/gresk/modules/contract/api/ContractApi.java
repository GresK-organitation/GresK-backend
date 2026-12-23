package com.gresk.modules.contract.api;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/** Lo que otros módulos necesitan de los contratos. */
public interface ContractApi {

    /** El contrato que manda en cada evento: el último firmado o, si no hay, el último que se tocó. Sin contrato, no aparece. */
    Map<UUID, EventContractView> findMainByEvent(Collection<UUID> eventIds);
}
