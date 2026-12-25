package com.gresk.modules.artist.infrastructure.persistence.repository.epk;

import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkShareLinkEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface EpkShareLinkJpaRepository extends JpaRepository<EpkShareLinkEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM EpkShareLinkEntity l WHERE l.token = :token")
    Optional<EpkShareLinkEntity> findByTokenForUpdate(@Param("token") String token);
}
