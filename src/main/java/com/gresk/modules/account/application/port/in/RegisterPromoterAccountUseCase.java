package com.gresk.modules.account.application.port.in;

import com.gresk.modules.account.application.command.RegisterPromoterAccountCommand;
import com.gresk.shared.domain.id.AccountId;

/** Alta de una promotora: no puede entrar hasta que un admin la aprueba. */
public interface RegisterPromoterAccountUseCase {

    AccountId execute(RegisterPromoterAccountCommand command);
}
