package com.gresk.modules.show.api;

import java.util.UUID;

/**
 * Una producción, en lo que importa fuera de su módulo.
 *
 * @param eventId su ficha de venta; {@code null} si aún no la tiene
 */
public record ShowView(UUID id, String name, UUID eventId) {}
