package com.gresk.modules.account.application.port.in;

import java.util.UUID;

/** Un admin suspende una cuenta activa y cierra sus sesiones. */
public interface SuspendAccountUseCase {

    void execute(UUID accountId);
}
