package com.gresk.modules.expense.application.usecase;

import java.time.LocalDate;
import java.time.ZoneId;

/** Las fechas de pago y de vencimiento son días de España, esté donde esté el servidor. */
final class ExpenseCalendar {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private ExpenseCalendar() {}

    static LocalDate today() {
        return LocalDate.now(ZONE);
    }
}
