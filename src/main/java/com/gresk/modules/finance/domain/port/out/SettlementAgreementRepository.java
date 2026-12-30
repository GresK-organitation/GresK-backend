package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface SettlementAgreementRepository {

    /** @throws com.gresk.modules.finance.domain.exception.SettlementAgreementAlreadyActiveException si es nuevo y el contrato ya tiene uno activo */
    SettlementAgreement save(SettlementAgreement agreement);

    Optional<SettlementAgreement> findByIdAndPromoterId(SettlementAgreementId id, PromoterId promoterId);

    Optional<SettlementAgreement> findActiveByContract(ContractId contractId);

    /** Los que existan de esos, por id. */
    Map<SettlementAgreementId, SettlementAgreement> findAll(Collection<SettlementAgreementId> ids);
}
