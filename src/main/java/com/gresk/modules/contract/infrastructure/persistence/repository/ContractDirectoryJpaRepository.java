package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractEntity;
import com.gresk.shared.domain.LinkStatus;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ContractDirectoryJpaRepository extends org.springframework.data.repository.Repository<ContractEntity, UUID> {

    @Query("""
            SELECT new com.gresk.modules.contract.api.ContractSummaryView(c.id, c.referenceNumber, CAST(c.type AS string), CAST(c.status AS string),
                                                                          c.partyB.name, c.financial.feeAmount, c.financial.feeCurrency)
            FROM ContractEntity c
            WHERE c.promoterId = :promoterId AND (c.showId = :showId OR c.linkedEventId = :eventId)
            ORDER BY c.updatedAt DESC, c.id DESC""")
    List<ContractSummaryView> findByShow(@Param("showId") UUID showId, @Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId);

    @Query("""
            SELECT new com.gresk.modules.contract.api.ContractSummaryView(c.id, c.referenceNumber, CAST(c.type AS string), CAST(c.status AS string),
                                                                          c.partyB.name, c.financial.feeAmount, c.financial.feeCurrency)
            FROM ContractEntity c
            WHERE c.promoterId = :promoterId AND c.linkStatus = LinkStatus.UNASSIGNED
            ORDER BY c.updatedAt DESC, c.id DESC""")
    List<ContractSummaryView> findUnassigned(@Param("promoterId") UUID promoterId, Limit limit);

    int countByPromoterIdAndLinkStatus(UUID promoterId, LinkStatus status);

    @Query("""
            SELECT new com.gresk.modules.contract.api.ContractSummaryView(c.id, c.referenceNumber, CAST(c.type AS string), CAST(c.status AS string),
                                                                          c.partyB.name, c.financial.feeAmount, c.financial.feeCurrency)
            FROM ContractEntity c
            WHERE c.promoterId = :promoterId AND (c.referenceNumber ILIKE :pattern ESCAPE '!' OR c.partyB.name ILIKE :pattern ESCAPE '!')
            ORDER BY c.updatedAt DESC, c.id DESC""")
    List<ContractSummaryView> search(@Param("promoterId") UUID promoterId, @Param("pattern") String pattern, Limit limit);
}
