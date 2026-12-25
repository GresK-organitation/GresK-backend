package com.gresk.modules.agenda.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Una tarea que otro módulo deja en la agenda de la promotora.
 *
 * @param id    lo elige quien la crea: pedir dos veces la misma no la duplica
 * @param at    el momento en que se pinta en la agenda
 * @param color `#RRGGBB`
 */
public record NewTask(UUID id, UUID promoterId, String title, String description, Instant at, String color, String label) {}
