package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.ScheduleDepositCommand;
import com.gresk.modules.finance.domain.model.PaymentInstallment;

/** Apunta un anticipo del caché de un contrato propio. */
public interface ScheduleDepositUseCase {

    PaymentInstallment execute(ScheduleDepositCommand command);
}
