package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.api.ArtistPayment;
import com.gresk.modules.finance.api.ArtistPaymentApi;
import com.gresk.modules.finance.application.command.PayInstallmentCommand;
import com.gresk.modules.finance.application.port.in.PayInstallmentUseCase;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ArtistPaymentApiService implements ArtistPaymentApi {

    private final PayInstallmentUseCase payInstallment;
    private final PaymentInstallmentRepository installments;

    @Override
    public void payInstallment(UUID installmentId, UUID promoterId, ArtistPayment payment) {
        payInstallment.execute(new PayInstallmentCommand(installmentId, promoterId, payment.date(), payment.method(), payment.withholding(),
                payment.withholdingRate(), null));
    }

    @Override
    public void payRemainingFee(UUID contractId, UUID settlementId, UUID promoterId, Money amount, ArtistPayment payment) {
        PaymentInstallment remaining = installments.save(PaymentInstallment.scheduleBalance(PromoterId.of(promoterId), ContractId.of(contractId),
                settlementId == null ? null : new SettlementId(settlementId), amount, payment.date(), "Resto del caché"));
        payInstallment(remaining.getId().value(), promoterId, payment);
    }
}
