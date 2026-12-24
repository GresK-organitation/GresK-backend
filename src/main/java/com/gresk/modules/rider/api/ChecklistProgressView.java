package com.gresk.modules.rider.api;

/**
 * Cómo va el rider de un evento.
 *
 * @param required cuántas cosas son imprescindibles
 * @param pending  cuántas de esas faltan por confirmar
 */
public record ChecklistProgressView(int required, int pending) {}
