package com.gresk.modules.discovery.infrastructure.persistence.repository;

import com.gresk.modules.discovery.infrastructure.persistence.entity.GeoCityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GeoCityJpaRepository extends JpaRepository<GeoCityEntity, UUID> {
    Optional<GeoCityEntity> findBySlug(String slug);
}
