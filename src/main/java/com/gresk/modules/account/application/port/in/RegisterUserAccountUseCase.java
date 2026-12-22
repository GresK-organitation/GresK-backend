package com.gresk.modules.account.application.port.in;

import com.gresk.modules.account.application.command.RegisterUserAccountCommand;
import com.gresk.shared.domain.id.AccountId;

/** Alta de un fan: entra en cuanto se registra. */
public interface RegisterUserAccountUseCase {

    AccountId execute(RegisterUserAccountCommand command);
}
