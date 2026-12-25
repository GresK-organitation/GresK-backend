package com.gresk.modules.show.infrastructure.persistence.repository;

import com.gresk.modules.show.api.ShowSummaryView;
import com.gresk.modules.show.infrastructure.persistence.entity.ShowEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowDirectoryJpaRepository extends org.springframework.data.repository.Repository<ShowEntity, UUID> {

    @Query("""
            SELECT new com.gresk.modules.show.api.ShowSummaryView(s.id, s.name, CAST(s.status AS string), s.scheduledDate, s.venueName,
                                                                  s.confirmedCapacity, s.venueId, s.linkedMarketplaceEventId)
            FROM ShowEntity s
            WHERE s.id = :id AND s.promoterId = :promoterId""")
    Optional<ShowSummaryView> findSummary(@Param("id") UUID id, @Param("promoterId") UUID promoterId);

    @Query("""
            SELECT new com.gresk.modules.show.api.ShowSummaryView(s.id, s.name, CAST(s.status AS string), s.scheduledDate, s.venueName,
                                                                  s.confirmedCapacity, s.venueId, s.linkedMarketplaceEventId)
            FROM ShowEntity s
            WHERE s.promoterId = :promoterId AND s.status NOT IN (ShowStatus.LIQUIDADO, ShowStatus.CANCELADO)
            ORDER BY s.scheduledDate DESC NULLS LAST, s.id""")
    List<ShowSummaryView> findOpen(@Param("promoterId") UUID promoterId, Limit limit);

    @Query("""
            SELECT new com.gresk.modules.show.api.ShowSummaryView(s.id, s.name, CAST(s.status AS string), s.scheduledDate, s.venueName,
                                                                  s.confirmedCapacity, s.venueId, s.linkedMarketplaceEventId)
            FROM ShowEntity s
            WHERE s.promoterId = :promoterId AND (s.name ILIKE :pattern ESCAPE '!' OR s.venueName ILIKE :pattern ESCAPE '!')
            ORDER BY s.scheduledDate DESC NULLS LAST, s.id""")
    List<ShowSummaryView> search(@Param("promoterId") UUID promoterId, @Param("pattern") String pattern, Limit limit);
}
