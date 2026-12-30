package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.api.InvoicedIncome;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.EventFinancialPlanId;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.domain.model.InvoiceCounter;
import com.gresk.modules.finance.domain.model.InvoiceId;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.PaymentInstallmentId;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.SettlementAgreementStatus;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.SupplierInvoiceId;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.finance.domain.port.out.InvoiceCounterRepository;
import com.gresk.modules.finance.domain.port.out.InvoiceRepository;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Los repositorios de finanzas, en memoria. */
class InMemoryFinance {

    final Map<EventFinancialPlanId, EventFinancialPlan> planRows = new LinkedHashMap<>();
    final Map<InvoiceId, Invoice> invoiceRows = new LinkedHashMap<>();
    final Map<PaymentInstallmentId, PaymentInstallment> installmentRows = new LinkedHashMap<>();
    final Map<SettlementAgreementId, SettlementAgreement> agreementRows = new LinkedHashMap<>();
    final Map<SettlementId, Settlement> settlementRows = new LinkedHashMap<>();
    final Map<SupplierInvoiceId, SupplierInvoice> supplierInvoiceRows = new LinkedHashMap<>();
    final Map<String, InvoiceCounter> counterRows = new HashMap<>();

    final EventFinancialPlanRepository plans = new EventFinancialPlanRepository() {
        @Override
        public EventFinancialPlan save(EventFinancialPlan plan) {
            planRows.put(plan.getId(), plan);
            return plan;
        }

        @Override
        public Optional<EventFinancialPlan> findByIdAndPromoterId(EventFinancialPlanId id, PromoterId promoterId) {
            return Optional.ofNullable(planRows.get(id)).filter(plan -> plan.getPromoterId().equals(promoterId));
        }

        @Override
        public Optional<EventFinancialPlan> findByEvent(EventId eventId, PromoterId promoterId) {
            return planRows.values().stream().filter(plan -> plan.getEventId().equals(eventId) && plan.getPromoterId().equals(promoterId)).findFirst();
        }
    };

    final InvoiceRepository invoices = new InvoiceRepository() {
        @Override
        public Invoice save(Invoice invoice) {
            invoiceRows.put(invoice.getId(), invoice);
            return invoice;
        }

        @Override
        public Optional<Invoice> findByIdAndPromoterId(InvoiceId id, PromoterId promoterId) {
            return Optional.ofNullable(invoiceRows.get(id)).filter(invoice -> invoice.getPromoterId().equals(promoterId));
        }

        @Override
        public boolean isRectified(InvoiceId id) {
            return invoiceRows.values().stream().anyMatch(invoice -> invoice.getRectification() != null && invoice.getRectification().invoiceId().equals(id));
        }

        @Override
        public List<InvoicedIncome> sumByEvents(Collection<EventId> eventIds, PromoterId promoterId) {
            return List.of();
        }

        @Override
        public PageResult<Invoice> findByEvent(EventId eventId, PromoterId promoterId, PageQuery page) {
            return page(invoiceRows.values().stream().filter(invoice -> invoice.getEventId().equals(eventId) && invoice.getPromoterId().equals(promoterId)).toList(), page);
        }
    };

    final InvoiceCounterRepository counters = new InvoiceCounterRepository() {
        @Override
        public InvoiceCounter lock(PromoterId promoterId, InvoiceSeries series, int year) {
            InvoiceCounter saved = counterRows.get(promoterId + "/" + series + "/" + year);
            return saved == null ? new InvoiceCounter(promoterId, series, year, 0, null) : saved;
        }

        @Override
        public void save(InvoiceCounter counter) {
            counterRows.put(counter.getPromoterId() + "/" + counter.getSeries() + "/" + counter.getYear(), counter);
        }
    };

    final PaymentInstallmentRepository installments = new PaymentInstallmentRepository() {
        @Override
        public PaymentInstallment save(PaymentInstallment installment) {
            installmentRows.put(installment.getId(), installment);
            return installment;
        }

        @Override
        public Optional<PaymentInstallment> findByIdAndPromoterId(PaymentInstallmentId id, PromoterId promoterId) {
            return Optional.ofNullable(installmentRows.get(id)).filter(installment -> installment.getPromoterId().equals(promoterId));
        }

        @Override
        public PageResult<PaymentInstallment> findByContract(ContractId contractId, PromoterId promoterId, PageQuery page) {
            return page(findByContract(contractId).stream().filter(installment -> installment.getPromoterId().equals(promoterId)).toList(), page);
        }

        @Override
        public List<PaymentInstallment> findByContract(ContractId contractId) {
            return installmentRows.values().stream().filter(installment -> installment.getContractId().equals(contractId)).toList();
        }

        @Override
        public List<PaymentInstallment> findByContracts(Collection<ContractId> contractIds, PromoterId promoterId) {
            return installmentRows.values().stream().filter(installment -> contractIds.contains(installment.getContractId()))
                    .filter(installment -> installment.getPromoterId().equals(promoterId))
                    .sorted(Comparator.comparing(PaymentInstallment::getDueDate)).toList();
        }

        @Override
        public List<PaymentInstallment> findBySettlement(SettlementId settlementId) {
            return installmentRows.values().stream().filter(installment -> settlementId.equals(installment.getSettlementId())).toList();
        }

        @Override
        public List<PaymentInstallment> findReplacedBy(SettlementId settlementId) {
            return installmentRows.values().stream().filter(installment -> settlementId.equals(installment.getReplacedBy())).toList();
        }
    };

    final SettlementAgreementRepository agreements = new SettlementAgreementRepository() {
        @Override
        public SettlementAgreement save(SettlementAgreement agreement) {
            agreementRows.put(agreement.getId(), agreement);
            return agreement;
        }

        @Override
        public Optional<SettlementAgreement> findByIdAndPromoterId(SettlementAgreementId id, PromoterId promoterId) {
            return Optional.ofNullable(agreementRows.get(id)).filter(agreement -> agreement.getPromoterId().equals(promoterId));
        }

        @Override
        public Optional<SettlementAgreement> findActiveByContract(ContractId contractId) {
            return agreementRows.values().stream()
                    .filter(agreement -> agreement.getContractId().equals(contractId) && agreement.getStatus() == SettlementAgreementStatus.ACTIVE).findFirst();
        }

        @Override
        public Map<SettlementAgreementId, SettlementAgreement> findAll(Collection<SettlementAgreementId> ids) {
            return agreementRows;
        }
    };

    final SettlementRepository settlements = new SettlementRepository() {
        @Override
        public Settlement save(Settlement settlement) {
            settlementRows.put(settlement.getId(), settlement);
            return settlement;
        }

        @Override
        public Optional<Settlement> findByIdAndPromoterId(SettlementId id, PromoterId promoterId) {
            return Optional.ofNullable(settlementRows.get(id)).filter(settlement -> settlement.getPromoterId().equals(promoterId));
        }

        @Override
        public Optional<Settlement> lock(SettlementId id) {
            return Optional.ofNullable(settlementRows.get(id));
        }

        @Override
        public Optional<Settlement> findCurrent(SettlementAgreementId agreementId) {
            return settlementRows.values().stream()
                    .filter(settlement -> settlement.getAgreementId().equals(agreementId) && settlement.getStatus() != SettlementStatus.VOIDED).findFirst();
        }

        @Override
        public Map<ContractId, Settlement> findCurrentByContracts(Collection<ContractId> contractIds, PromoterId promoterId) {
            Map<ContractId, Settlement> current = new HashMap<>();
            contractIds.forEach(id -> agreements.findActiveByContract(id).flatMap(agreement -> findCurrent(agreement.getId()))
                    .filter(settlement -> settlement.getPromoterId().equals(promoterId)).ifPresent(settlement -> current.put(id, settlement)));
            return current;
        }

        @Override
        public PageResult<Settlement> findByPromoter(PromoterId promoterId, PageQuery page) {
            return page(settlementRows.values().stream().filter(settlement -> settlement.getPromoterId().equals(promoterId)).toList(), page);
        }
    };

    final SupplierInvoiceRepository supplierInvoices = new SupplierInvoiceRepository() {
        @Override
        public SupplierInvoice save(SupplierInvoice invoice) {
            supplierInvoiceRows.put(invoice.getId(), invoice);
            return invoice;
        }

        @Override
        public Optional<SupplierInvoice> findByIdAndPromoterId(SupplierInvoiceId id, PromoterId promoterId) {
            return Optional.ofNullable(supplierInvoiceRows.get(id)).filter(invoice -> invoice.getPromoterId().equals(promoterId));
        }

        @Override
        public boolean existsByCostLine(CostLineId costLineId) {
            return supplierInvoiceRows.values().stream().anyMatch(invoice -> invoice.getCostLineId().equals(costLineId));
        }

        @Override
        public boolean existsByNumber(PromoterId promoterId, String supplierName, String invoiceNumber) {
            return supplierInvoiceRows.values().stream().anyMatch(invoice -> invoice.getPromoterId().equals(promoterId)
                    && supplierName.strip().equalsIgnoreCase(invoice.getSupplier().name())
                    && invoiceNumber.strip().equalsIgnoreCase(invoice.getSupplierInvoiceNumber()));
        }

        @Override
        public PageResult<SupplierInvoice> findByEvent(EventId eventId, PromoterId promoterId, PageQuery page) {
            return page(supplierInvoiceRows.values().stream()
                    .filter(invoice -> invoice.getEventId().equals(eventId) && invoice.getPromoterId().equals(promoterId)).toList(), page);
        }
    };

    final FinanceLookup lookup = new FinanceLookup(plans, invoices, installments, agreements, settlements, supplierInvoices);

    private static <T> PageResult<T> page(List<T> rows, PageQuery page) {
        return new PageResult<>(rows, page, rows.size());
    }
}
