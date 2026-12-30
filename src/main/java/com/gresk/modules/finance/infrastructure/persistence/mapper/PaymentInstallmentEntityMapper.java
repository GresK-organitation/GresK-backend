package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.PaymentInstallmentId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;
import com.gresk.modules.finance.infrastructure.persistence.entity.PaymentInstallmentEntity;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class PaymentInstallmentEntityMapper {

    public PaymentInstallment toDomain(PaymentInstallmentEntity entity) {
        Withholding withholding = entity.getWithholdingKind() == null ? null : new Withholding(entity.getWithholdingKind(), entity.getWithholdingRate(),
                Money.of(entity.getWithholdingTaxBase(), entity.getCurrency()), Money.of(entity.getWithheldAmount(), entity.getCurrency()),
                entity.getExemptionReason());
        return PaymentInstallment.reconstitute(new PaymentInstallmentId(entity.getId()), PromoterId.of(entity.getPromoterId()), entity.getPurpose(),
                ContractId.of(entity.getContractId()), entity.getSettlementId() == null ? null : new SettlementId(entity.getSettlementId()),
                Money.of(entity.getAmount(), entity.getCurrency()), entity.getDescription(), entity.getDueDate(), entity.getStatus(),
                entity.getReplacedBySettlementId() == null ? null : new SettlementId(entity.getReplacedBySettlementId()),
                entity.getPaidDate(), entity.getPaymentMethod(), withholding);
    }

    public PaymentInstallmentEntity toEntity(PaymentInstallment installment) {
        PaymentInstallmentEntity.PaymentInstallmentEntityBuilder entity = PaymentInstallmentEntity.builder()
                .id(installment.getId().value()).promoterId(installment.getPromoterId().value()).purpose(installment.getPurpose())
                .contractId(installment.getContractId().value())
                .settlementId(installment.getSettlementId() == null ? null : installment.getSettlementId().value())
                .amount(installment.getAmount().amount()).currency(installment.getAmount().currency()).description(installment.getDescription())
                .dueDate(installment.getDueDate()).status(installment.getStatus())
                .replacedBySettlementId(installment.getReplacedBy() == null ? null : installment.getReplacedBy().value()).paidDate(installment.getPaidDate())
                .paymentMethod(installment.getPaymentMethod());
        Withholding withholding = installment.getWithholding();
        if (withholding != null) {
            entity.withholdingKind(withholding.kind()).withholdingRate(withholding.ratePercentage()).withholdingTaxBase(withholding.taxBase().amount())
                    .withheldAmount(withholding.withheldAmount().amount()).exemptionReason(withholding.exemptionReason());
        }
        return entity.build();
    }
}
