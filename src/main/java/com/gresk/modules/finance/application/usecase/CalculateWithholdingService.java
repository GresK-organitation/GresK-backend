package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.application.port.in.CalculateWithholdingUseCase;
import com.gresk.modules.finance.application.query.CalculateWithholdingQuery;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Service;

@Service
public class CalculateWithholdingService implements CalculateWithholdingUseCase {

    @Override
    public Withholding execute(CalculateWithholdingQuery query) {
        return Withholding.of(Money.of(query.taxBase(), Currencies.orDefault(query.currency())), query.kind(), query.rate(), query.exemptionReason());
    }
}
