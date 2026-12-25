package com.gresk.modules.email.infrastructure.persistence.repository;

import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.infrastructure.persistence.entity.GmailAccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GmailAccountJpaRepository extends JpaRepository<GmailAccountEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM GmailAccountEntity a WHERE a.promoterId = :promoterId")
    Optional<GmailAccountEntity> findByIdForUpdate(@Param("promoterId") UUID promoterId);

    @Query("SELECT a FROM GmailAccountEntity a WHERE LOWER(a.gmailAddress) = LOWER(:address)")
    List<GmailAccountEntity> findByAddress(@Param("address") String address);

    List<GmailAccountEntity> findByStatusNot(GmailStatus status);
}
