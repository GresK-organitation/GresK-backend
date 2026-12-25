package com.gresk.modules.show.infrastructure.persistence.repository;

import com.gresk.modules.show.infrastructure.persistence.entity.ShowEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowFinancesJpaRepository extends org.springframework.data.repository.Repository<ShowEntity, UUID> {

    String FINANCES = """
            SELECT s.id AS id, s.name AS name, CAST(s.status AS string) AS status, s.scheduledDate AS date, s.linkedMarketplaceEventId AS eventId,
                   s.settlementActualAttendance AS attendance, s.settlementActualRevenue AS revenue, s.settlementActualCosts AS costs,
                   s.settlementNetResult AS net, s.settlementSettledAt AS closedAt
            FROM ShowEntity s WHERE s.promoterId = :promoterId""";

    @Query(FINANCES + " ORDER BY s.scheduledDate DESC NULLS LAST, s.id")
    List<FinancesRow> findAll(@Param("promoterId") UUID promoterId);

    @Query(FINANCES + " AND s.id = :id")
    Optional<FinancesRow> find(@Param("id") UUID id, @Param("promoterId") UUID promoterId);

    /** {@code NO KEY}: no estorba a quien apunte filas que cuelgan de la producción. */
    @Query(nativeQuery = true, value = "SELECT id FROM shows WHERE id = :id AND promoter_id = :promoterId FOR NO KEY UPDATE")
    Optional<UUID> lock(@Param("id") UUID id, @Param("promoterId") UUID promoterId);

    interface FinancesRow {
        UUID getId();
        String getName();
        String getStatus();
        Instant getDate();
        UUID getEventId();
        Integer getAttendance();
        BigDecimal getRevenue();
        BigDecimal getCosts();
        BigDecimal getNet();
        Instant getClosedAt();
    }
}
