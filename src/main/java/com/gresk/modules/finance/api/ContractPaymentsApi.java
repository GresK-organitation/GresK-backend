package com.gresk.modules.finance.api;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/** La liquidación y los plazos de los contratos de una promotora. */
public interface ContractPaymentsApi {

    /** De cada contrato. Los que no tienen nada, o son de otra promotora, salen con {@link ContractPaymentsView#NONE}. */
    Map<UUID, ContractPaymentsView> findByContracts(Collection<UUID> contractIds, UUID promoterId);
}
