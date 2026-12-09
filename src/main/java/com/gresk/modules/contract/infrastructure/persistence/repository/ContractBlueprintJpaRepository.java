package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.infrastructure.persistence.entity.ContractBlueprintEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ContractBlueprintJpaRepository extends JpaRepository<ContractBlueprintEntity, UUID> {

    /** Las de sistema primero y, después, las propias por nombre. */
    @Query("""
            SELECT b FROM ContractBlueprintEntity b
             WHERE b.promoterId IS NULL OR b.promoterId = :promoterId
             ORDER BY CASE WHEN b.promoterId IS NULL THEN 0 ELSE 1 END, b.name
            """)
    List<ContractBlueprintEntity> findVisibleTo(UUID promoterId);
}
