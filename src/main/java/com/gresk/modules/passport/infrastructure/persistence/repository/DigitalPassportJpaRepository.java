package com.gresk.modules.passport.infrastructure.persistence.repository;

import com.gresk.modules.passport.infrastructure.persistence.entity.DigitalPassportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DigitalPassportJpaRepository extends JpaRepository<DigitalPassportEntity, UUID> {}
