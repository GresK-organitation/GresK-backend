package com.gresk.modules.discovery.domain.port.out;

import com.gresk.shared.domain.id.UserId;

/** Pone en fila las operaciones de una misma persona, para que dos toques seguidos no se pisen ni se salten el tope diario. */
public interface FanTurnPort {

    /** Espera a que acabe cualquier otra operación de esa persona y retiene el turno hasta el final de la transacción en curso. */
    void take(UserId userId);
}
