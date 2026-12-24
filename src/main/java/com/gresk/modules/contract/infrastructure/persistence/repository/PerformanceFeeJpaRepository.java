package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface PerformanceFeeJpaRepository extends org.springframework.data.repository.Repository<ContractEntity, UUID> {

    String FEES = """
            SELECT c.id AS id, c.showId AS showId, c.linkedEventId AS eventId, c.referenceNumber AS referenceNumber, c.status AS status,
                   c.partyB.name AS artistName, c.financial.feeAmount AS fee, CAST(c.financial.whtType AS string) AS withholdingType,
                   c.financial.whtRatePercentage AS withholdingRate, c.signedPdfKey AS signedPdfKey
            FROM ContractEntity c
            WHERE c.promoterId = :promoterId AND c.type = ContractType.PERFORMANCE AND c.financial.feeAmount IS NOT NULL
              AND c.status NOT IN (ContractStatus.CANCELLED, ContractStatus.VOIDED)
            """;
    String HIGHEST_FIRST = " ORDER BY c.financial.feeAmount DESC, c.id";

    @Query(FEES + HIGHEST_FIRST)
    List<FeeRow> findAll(@Param("promoterId") UUID promoterId);

    @Query(FEES + " AND (c.showId = :showId OR (c.showId IS NULL AND c.linkedEventId = :eventId))" + HIGHEST_FIRST)
    List<FeeRow> findByShow(@Param("showId") UUID showId, @Param("eventId") UUID eventId, @Param("promoterId") UUID promoterId);

    interface FeeRow {
        UUID getId();
        UUID getShowId();
        UUID getEventId();
        String getReferenceNumber();
        ContractStatus getStatus();
        String getArtistName();
        BigDecimal getFee();
        String getWithholdingType();
        BigDecimal getWithholdingRate();
        String getSignedPdfKey();
    }
}
