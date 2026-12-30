package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.AttributePurchaseCommand;

/** El sistema apunta qué recomendación trajo una compra. Repetirlo no la cuenta dos veces. */
public interface AttributePurchaseUseCase {

    void execute(AttributePurchaseCommand command);
}
