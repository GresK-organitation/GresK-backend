package com.gresk.modules.agenda.domain.model.valueobject;

import java.time.Instant;

/**
 * El canal por el que el proveedor avisa de cambios: un <i>watch</i> de Google o una suscripción de Microsoft.
 *
 * @param resourceId solo Google; hace falta para cerrarlo
 */
public record WatchChannel(String id, String resourceId, Instant expiresAt) {}
