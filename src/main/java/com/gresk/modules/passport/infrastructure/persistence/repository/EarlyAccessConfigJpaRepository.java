package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.EarlyAccessConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EarlyAccessConfigJpaRepository extends JpaRepository<EarlyAccessConfigEntity, UUID> {}
