package com.gresk.modules.promoter.infrastructure.persistence.repository;

import com.gresk.modules.promoter.infrastructure.persistence.entity.PromoterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PromoterJpaRepository extends JpaRepository<PromoterEntity, UUID> {}
