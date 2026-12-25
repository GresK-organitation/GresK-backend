package com.gresk.modules.finance.api;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** Los plazos de pago, para verlos desde otros módulos. */
public interface InstallmentApi {

    /** Los de esos contratos que sean de la promotora, por fecha de vencimiento. */
    List<InstallmentView> findByContracts(Collection<UUID> contractIds, UUID promoterId);
}
