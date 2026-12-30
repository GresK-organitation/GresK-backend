package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** El calendario de pagos de un contrato, por fecha de vencimiento. */
public interface ListContractInstallmentsUseCase {

    PageResult<PaymentInstallment> execute(UUID contractId, UUID promoterId, PageQuery page);
}
