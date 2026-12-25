package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;
import com.gresk.shared.domain.valueobject.Percentage;

import java.math.BigDecimal;

/** Lo que se espera ingresar: precio medio de la entrada y qué parte del aforo se venderá. */
public record RevenueAssumptions(BigDecimal avgTicketPrice, Percentage expectedSelloutPercent, String currency) {

    public RevenueAssumptions {
        if (avgTicketPrice == null || avgTicketPrice.signum() <= 0) {
            throw new InvalidShowDataException("El precio medio de la entrada tiene que ser mayor que 0.");
        }
        if (expectedSelloutPercent == null) throw new InvalidShowDataException("Indica qué parte del aforo esperas vender.");
        if (currency == null || currency.isBlank()) throw new InvalidShowDataException("Indica la moneda.");
    }
}
