package com.gresk.modules.artist.application.usecase.metrics;

import java.time.LocalDate;
import java.time.ZoneId;

/** Las fechas de las mediciones son las de España, esté donde esté el servidor. */
final class SnapshotDates {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private SnapshotDates() {}

    static LocalDate today() {
        return LocalDate.now(ZONE);
    }
}
