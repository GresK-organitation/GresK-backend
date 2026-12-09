package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.infrastructure.persistence.entity.ThreadNegotiationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ThreadNegotiationJpaRepository extends JpaRepository<ThreadNegotiationEntity, UUID> {

    Optional<ThreadNegotiationEntity> findByPromoterIdAndThreadIdExternal(UUID promoterId, String threadIdExternal);

    @Query("""
            select n from ThreadNegotiationEntity n
             where n.promoterId = :promoterId
               and n.threadIdExternal in (select m.externalThreadId from EmailMessageEntity m
                                           where m.showId = :showId and m.promoterId = :promoterId
                                             and m.externalThreadId is not null)
             order by n.updatedAt desc
            """)
    List<ThreadNegotiationEntity> findByShow(@Param("showId") UUID showId, @Param("promoterId") UUID promoterId);
}
