package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.id.UserId;

/** Pone en fila las operaciones de una misma persona, para que dos toques seguidos no se pisen. */
public interface UserTurnPort {

    /** 
     * Espera a que acabe cualquier otra operación de esa persona en ese ámbito y retiene el turno hasta el final de la
     * transacción en curso.
     *
     * @param scope lo que se pone en fila, normalmente el nombre del módulo; ámbitos distintos no se esperan entre sí
      */
    void take(String scope, UserId userId);
}
