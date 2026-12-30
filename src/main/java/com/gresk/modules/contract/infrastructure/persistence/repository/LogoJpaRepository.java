package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.infrastructure.persistence.entity.LogoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LogoJpaRepository extends JpaRepository<LogoEntity, UUID> {}
