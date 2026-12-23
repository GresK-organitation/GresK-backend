package com.gresk.modules.finance.application.usecase;

import java.time.LocalDate;
import java.time.ZoneId;

/** Las fechas de facturas y pagos son días de España, esté donde esté el servidor. */
final class FinanceCalendar {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private FinanceCalendar() {}

    static LocalDate today() {
        return LocalDate.now(ZONE);
    }
}
