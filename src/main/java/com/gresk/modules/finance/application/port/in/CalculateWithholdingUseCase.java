package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.query.CalculateWithholdingQuery;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;

/** Cuánto se retendría en un pago. No guarda nada. */
public interface CalculateWithholdingUseCase {

    Withholding execute(CalculateWithholdingQuery query);
}
