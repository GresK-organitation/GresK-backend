package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.PaymentInstallmentId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentInstallmentRepository {

    PaymentInstallment save(PaymentInstallment installment);

    Optional<PaymentInstallment> findByIdAndPromoterId(PaymentInstallmentId id, PromoterId promoterId);

    /** Por fecha de vencimiento. */
    PageResult<PaymentInstallment> findByContract(ContractId contractId, PromoterId promoterId, PageQuery page);

    /** Todos los del contrato, por fecha de vencimiento. */
    List<PaymentInstallment> findByContract(ContractId contractId);

    /** Los que creó esa liquidación. */
    List<PaymentInstallment> findBySettlement(SettlementId settlementId);

    /** Los que canceló esa liquidación al aprobarse. */
    List<PaymentInstallment> findReplacedBy(SettlementId settlementId);

    /** Los de esos contratos que sean de la promotora, por fecha de vencimiento. */
    List<PaymentInstallment> findByContracts(Collection<ContractId> contractIds, PromoterId promoterId);
}
