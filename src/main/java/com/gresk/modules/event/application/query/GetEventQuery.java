package com.gresk.modules.event.application.query;

/** @param viewerId cuenta que pregunta, o {@code null} si no ha iniciado sesión: un borrador solo lo ve su promotora */
public record GetEventQuery(String eventId, String viewerId) {
}
