package com.gresk.modules.artist.domain.model.profile;

import java.time.Instant;

/**
 * La actividad de un artista con su promotora.
 *
 * @param next             {@code null} si no tiene ningún concierto por delante
 * @param lastEventDate    {@code null} si aún no ha tocado
 * @param pendingDocAlerts avisos de documentación sin leer
 * @param openContracts    contratos en borrador o enviados
 */
public record ArtistSummary(NextGig next, Instant lastEventDate, int pendingDocAlerts, int openContracts) {}
