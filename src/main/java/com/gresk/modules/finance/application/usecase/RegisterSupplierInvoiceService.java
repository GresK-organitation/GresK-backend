package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.finance.application.command.Currencies;
import com.gresk.modules.finance.application.command.RegisterSupplierInvoiceCommand;
import com.gresk.modules.finance.application.port.in.RegisterSupplierInvoiceUseCase;
import com.gresk.modules.finance.domain.exception.DuplicateSupplierInvoiceException;
import com.gresk.modules.finance.domain.exception.EventFinancialPlanNotFoundException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.SupplierInvoice;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RegisterSupplierInvoiceService implements RegisterSupplierInvoiceUseCase {

    private final EventFinancialPlanRepository plans;
    private final SupplierInvoiceRepository supplierInvoices;
    private final EventApi events;

    @Override
    public SupplierInvoice execute(RegisterSupplierInvoiceCommand command) {
        EventFinancialPlan plan = plans.findByEvent(new EventId(command.eventId()), PromoterId.of(command.promoterId()))
                .orElseThrow(() -> new EventFinancialPlanNotFoundException(command.eventId()));
        if (!command.confirmDuplicate()) requireNew(command);
        String currency = Currencies.resolve(command.currency(), events.get(command.eventId()).currency());
        return supplierInvoices.save(SupplierInvoice.register(plan, new CostLineId(command.costLineId()), command.supplier(),
                command.supplierInvoiceNumber(), Money.of(command.amount(), currency), Money.of(command.taxAmount(), currency),
                command.issueDate(), command.dueDate()));
    }

    private void requireNew(RegisterSupplierInvoiceCommand command) {
        String number = command.supplierInvoiceNumber();
        String supplier = command.supplier().name();
        if (number == null || number.isBlank() || supplier == null) return;
        if (supplierInvoices.existsByNumber(PromoterId.of(command.promoterId()), supplier, number)) {
            throw new DuplicateSupplierInvoiceException(number.strip(), supplier.strip());
        }
    }
}
