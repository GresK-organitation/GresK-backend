package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.contract.api.ContractApi;
import com.gresk.modules.contract.api.ContractView;
import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.application.command.ScheduleDepositCommand;
import com.gresk.modules.finance.application.port.in.ScheduleDepositUseCase;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleDepositService implements ScheduleDepositUseCase {

    private final PaymentInstallmentRepository installments;
    private final ContractApi contracts;

    @Override
    public PaymentInstallment execute(ScheduleDepositCommand command) {
        ContractView contract = contracts.getOwned(command.contractId(), command.promoterId());
        String currency = Currencies.resolve(command.currency(), contract.currency());
        return installments.save(PaymentInstallment.scheduleDeposit(PromoterId.of(command.promoterId()), ContractId.of(command.contractId()),
                Money.of(command.amount(), currency), command.dueDate(), command.description()));
    }
}
