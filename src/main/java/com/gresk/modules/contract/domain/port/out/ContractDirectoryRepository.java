package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.UUID;

/** Lee lo justo de cada contrato para listarlo, sin sus cláusulas. El último que se tocó, primero. */
public interface ContractDirectoryRepository {

    /** @param eventId {@code null} si la producción no tiene ficha de venta */
    List<ContractSummaryView> findByShow(UUID showId, UUID eventId, PromoterId promoterId);

    List<ContractSummaryView> findUnassigned(PromoterId promoterId, int limit);

    int countUnassigned(PromoterId promoterId);

    List<ContractSummaryView> search(PromoterId promoterId, String text, int limit);
}
