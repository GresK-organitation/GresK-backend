package com.gresk.modules.tastemaker.infrastructure.persistence.repository;

import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerProfileEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TastemakerProfileJpaRepository extends JpaRepository<TastemakerProfileEntity, UUID> {

    Optional<TastemakerProfileEntity> findByAccountId(UUID accountId);

    boolean existsByAccountId(UUID accountId);

    List<TastemakerProfileEntity> findByStatus(TastemakerStatus status, Pageable pageable);
}
