package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

/** El resultado real de la producción, con importes de dos decimales. */
public record SettlementSummary(int actualAttendance, BigDecimal actualRevenue, BigDecimal actualCosts, BigDecimal netResult,
                                Instant settledAt) {

    public static SettlementSummary of(int attendance, BigDecimal revenue, BigDecimal costs) {
        if (attendance < 0) throw new InvalidShowDataException("La asistencia no puede ser negativa.");
        if (revenue == null || costs == null) throw new InvalidShowDataException("Indica los ingresos y los costes reales.");
        BigDecimal in = revenue.setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal out = costs.setScale(2, RoundingMode.HALF_EVEN);
        return new SettlementSummary(attendance, in, out, in.subtract(out), Instant.now());
    }
}
