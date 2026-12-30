package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.domain.exception.EventFinancialPlanNotFoundException;
import com.gresk.modules.finance.domain.exception.InvoiceNotFoundException;
import com.gresk.modules.finance.domain.exception.PaymentInstallmentNotFoundException;
import com.gresk.modules.finance.domain.exception.SettlementAgreementNotFoundException;
import com.gresk.modules.finance.domain.exception.SettlementNotFoundException;
import com.gresk.modules.finance.domain.exception.SupplierInvoiceNotFoundException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.EventFinancialPlanId;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.InvoiceId;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.PaymentInstallmentId;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.SupplierInvoiceId;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Busca lo que es de una promotora. Lo de otra, como si no existiera. */
@Component
@RequiredArgsConstructor
class FinanceLookup {

    private final EventFinancialPlanRepository plans;
    private final InvoiceRepository invoices;
    private final PaymentInstallmentRepository installments;
    private final SettlementAgreementRepository agreements;
    private final SettlementRepository settlements;
    private final SupplierInvoiceRepository supplierInvoices;

    EventFinancialPlan plan(UUID id, UUID promoterId) {
        return plans.findByIdAndPromoterId(new EventFinancialPlanId(id), PromoterId.of(promoterId))
                .orElseThrow(() -> new EventFinancialPlanNotFoundException(id));
    }

    Invoice invoice(UUID id, UUID promoterId) {
        return invoices.findByIdAndPromoterId(new InvoiceId(id), PromoterId.of(promoterId)).orElseThrow(() -> new InvoiceNotFoundException(id));
    }

    PaymentInstallment installment(UUID id, UUID promoterId) {
        return installments.findByIdAndPromoterId(new PaymentInstallmentId(id), PromoterId.of(promoterId))
                .orElseThrow(() -> new PaymentInstallmentNotFoundException(id));
    }

    SettlementAgreement agreement(UUID id, UUID promoterId) {
        return agreements.findByIdAndPromoterId(new SettlementAgreementId(id), PromoterId.of(promoterId))
                .orElseThrow(() -> new SettlementAgreementNotFoundException(id));
    }

    Settlement settlement(UUID id, UUID promoterId) {
        return settlements.findByIdAndPromoterId(new SettlementId(id), PromoterId.of(promoterId)).orElseThrow(() -> new SettlementNotFoundException(id));
    }

    SupplierInvoice supplierInvoice(UUID id, UUID promoterId) {
        return supplierInvoices.findByIdAndPromoterId(new SupplierInvoiceId(id), PromoterId.of(promoterId))
                .orElseThrow(() -> new SupplierInvoiceNotFoundException(id));
    }
}
