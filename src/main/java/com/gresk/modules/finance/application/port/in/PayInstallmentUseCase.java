package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.PayInstallmentCommand;
import com.gresk.modules.finance.domain.model.PaymentInstallment;

/** Anota el pago de un plazo con su retención. Si con él se salda la liquidación, esta pasa a pagada. */
public interface PayInstallmentUseCase {

    PaymentInstallment execute(PayInstallmentCommand command);
}
