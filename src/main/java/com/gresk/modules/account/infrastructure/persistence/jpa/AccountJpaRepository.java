package com.gresk.modules.account.infrastructure.persistence.jpa;

import com.gresk.modules.account.infrastructure.persistence.AccountEntity;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, UUID> {

    Optional<AccountEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRolesContaining(Role role);

    @Query(""" 
            SELECT a.status
            FROM AccountEntity a
            WHERE a.id = :id
            """)
    Optional<AccountStatus> findStatusById(
            @Param("id") UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountEntity> findWithLockById(UUID id);

    @Modifying
    @Query("UPDATE AccountEntity a SET a.passwordHash = :hash WHERE a.id = :id")
    void updatePasswordHash(@Param("id") UUID id, @Param("hash") String hash);
}
