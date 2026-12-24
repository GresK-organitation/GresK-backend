package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.infrastructure.persistence.entity.AuditTrailEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/** Sin los métodos de {@code JpaRepository} para cambiar o borrar: el registro solo se lee. */
public interface AuditTrailJpaRepository extends org.springframework.data.repository.Repository<AuditTrailEntity, UUID> {

    Page<AuditTrailEntity> findByContractId(UUID contractId, Pageable page);
}
