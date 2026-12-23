package com.gresk.modules.agenda.domain.model.valueobject;

import java.time.Instant;

/**
 * Un evento del calendario externo. Puede venir sin título o sin fecha.
 *
 * @param version cambia cada vez que se edita el evento; {@code null} si el proveedor no la da
 */
public record ExternalEvent(String id, String title, Instant startAt, Instant endAt, boolean allDay, String version) {}
