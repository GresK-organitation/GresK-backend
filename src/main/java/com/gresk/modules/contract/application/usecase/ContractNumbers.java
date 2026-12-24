package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.port.out.ContractRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.time.ZoneId;

/** Da a cada contrato nuevo su número: {@code GRK-2026-001}, seguido dentro de cada promotora y año. */
@Component
@RequiredArgsConstructor
class ContractNumbers {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final ContractRepository contracts;
    private final UserTurnPort turns;

    /** Hay que llamarlo dentro de la transacción que guarda el contrato: hasta que acaba, la promotora no recibe otro número. */
    String next(PromoterId promoterId) {
        turns.take("contract-number", UserId.of(promoterId.value()));
        int year = Year.now(ZONE).getValue();
        return "GRK-%d-%03d".formatted(year, contracts.findLastNumber(promoterId, year) + 1);
    }
}
