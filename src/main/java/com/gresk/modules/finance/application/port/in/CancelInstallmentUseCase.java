package com.gresk.modules.finance.application.port.in;

import java.util.UUID;

/** Cancela un plazo pendiente. */
public interface CancelInstallmentUseCase {

    void execute(UUID installmentId, UUID promoterId);
}
