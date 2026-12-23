package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface SettlementRepository {

    /** @throws com.gresk.shared.domain.exception.ConflictException si es nueva y el acuerdo ya tiene un borrador */
    Settlement save(Settlement settlement);

    Optional<Settlement> findByIdAndPromoterId(SettlementId id, PromoterId promoterId);

    /** Como está ahora mismo, y sin que nadie más pueda cambiarla hasta que acabe la transacción. */
    Optional<Settlement> lock(SettlementId id);

    /** La última de un acuerdo que no esté anulada. */
    Optional<Settlement> findCurrent(SettlementAgreementId agreementId);

    /** De la más reciente a la más antigua. */
    PageResult<Settlement> findByPromoter(PromoterId promoterId, PageQuery page);
}
