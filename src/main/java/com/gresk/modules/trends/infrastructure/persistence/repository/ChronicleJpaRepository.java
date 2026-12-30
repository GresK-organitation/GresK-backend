package com.gresk.modules.trends.infrastructure.persistence.repository;

import com.gresk.modules.trends.domain.model.ChronicleStatus;
import com.gresk.modules.trends.infrastructure.persistence.entity.ChronicleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface ChronicleJpaRepository extends JpaRepository<ChronicleEntity, UUID> {

    Page<ChronicleEntity> findByStatus(ChronicleStatus status, Pageable page);

    @Query("SELECT c.guid FROM ChronicleEntity c WHERE c.feedSourceId = :feedSourceId AND c.guid IN :guids")
    Set<String> findKnownGuids(UUID feedSourceId, Collection<String> guids);

    @Query("SELECT c.link FROM ChronicleEntity c WHERE c.link IN :links")
    Set<String> findKnownLinks(Collection<String> links);
}
