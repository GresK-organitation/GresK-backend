package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.infrastructure.persistence.entity.ContractBlueprintEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ContractBlueprintJpaRepository extends JpaRepository<ContractBlueprintEntity, UUID> {

    @Query("SELECT b FROM ContractBlueprintEntity b WHERE b.id = :id AND (b.promoterId IS NULL OR b.promoterId = :promoterId)")
    Optional<ContractBlueprintEntity> findVisible(UUID id, UUID promoterId);

    @Query("""
            SELECT b FROM ContractBlueprintEntity b WHERE b.promoterId IS NULL OR b.promoterId = :promoterId
            ORDER BY CASE WHEN b.promoterId IS NULL THEN 0 ELSE 1 END, b.name, b.id
            """)
    Page<ContractBlueprintEntity> findPage(UUID promoterId, Pageable page);
}
