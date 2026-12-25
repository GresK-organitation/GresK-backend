package com.gresk.modules.account.application.port.in;

import java.util.UUID;

/** Un admin aprueba a una promotora o reactiva una cuenta suspendida. */
public interface ActivateAccountUseCase {

    void execute(UUID accountId);
}
