package com.gresk.modules.finance.infrastructure.web.mapper;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;
import com.gresk.modules.finance.infrastructure.web.dto.PaymentInstallmentResponse;
import com.gresk.modules.finance.infrastructure.web.dto.SettlementAgreementResponse;
import com.gresk.modules.finance.infrastructure.web.dto.SettlementResponse;
import com.gresk.modules.finance.infrastructure.web.dto.WithholdingResponse;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

/** Plazos, retenciones y liquidaciones. */
@Component
public class ArtistPaymentWebMapper {

    public PaymentInstallmentResponse toResponse(PaymentInstallment installment) {
        Withholding withholding = installment.getWithholding();
        return new PaymentInstallmentResponse(installment.getId().value(), installment.getPurpose(), installment.getContractId().value(),
                installment.getSettlementId() == null ? null : installment.getSettlementId().value(), installment.getAmount().amount(),
                installment.getAmount().currency(), installment.getDescription(), installment.getDueDate(), installment.getStatus(), installment.getPaidDate(),
                installment.getPaymentMethod(), withholding == null ? null : toResponse(withholding));
    }

    public WithholdingResponse toResponse(Withholding withholding) {
        return new WithholdingResponse(withholding.kind(), withholding.ratePercentage(), withholding.taxBase().amount(), withholding.withheldAmount().amount(),
                withholding.netAmount().amount(), withholding.taxBase().currency(), withholding.exemptionReason());
    }

    public SettlementAgreementResponse toResponse(SettlementAgreement agreement) {
        DealTerms terms = agreement.getTerms();
        return new SettlementAgreementResponse(agreement.getId().value(), agreement.getContractId().value(), agreement.getEventId().value(), terms.type(),
                amount(terms.guaranteedAmount()), terms.artistPercentage(), amount(terms.revenueThreshold()), terms.percentageBase(), agreement.getContractFee().currency(),
                agreement.getContractFee().amount(), agreement.getArtist().name(), agreement.getStatus());
    }

    public SettlementResponse toResponse(SettlementDetails details) {
        Settlement settlement = details.settlement();
        SettlementAgreement agreement = details.agreement();
        DealTerms terms = agreement.getTerms();
        SettlementBreakdown breakdown = settlement.getBreakdown();
        EventView event = details.event();
        return new SettlementResponse(settlement.getId().value(), agreement.getId().value(), agreement.getContractId().value(), settlement.getEventId().value(),
                agreement.getArtist().name(), settlement.getStatus(), terms.type(), breakdown.artistPayable().currency(), amount(terms.guaranteedAmount()),
                terms.artistPercentage(), amount(terms.revenueThreshold()), terms.percentageBase(), breakdown.grossBoxOffice().amount(),
                breakdown.ticketVatRate(), breakdown.vatDeducted().amount(), breakdown.netBoxOffice().amount(),
                breakdown.ticketingCommissionDeducted().amount(), amount(breakdown.guaranteedComponent()), amount(breakdown.percentageComponent()),
                breakdown.artistPayable().amount(), details.paid().amount(), details.overpaid().amount(), event == null ? null : event.title(),
                event == null ? null : event.date(), event != null && event.isSaleOver(Instant.now()),
                agreement.getStatus() == SettlementAgreementStatus.ACTIVE, settlement.getCalculatedAt(), settlement.getApprovedAt());
    }

    private static BigDecimal amount(Money money) {
        return money == null ? null : money.amount();
    }
}
