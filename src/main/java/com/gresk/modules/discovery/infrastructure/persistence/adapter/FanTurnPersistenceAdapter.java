package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.port.out.FanTurnPort;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Un cerrojo de PostgreSQL que se suelta solo al acabar la transacción. No bloquea ninguna fila que usen otros módulos. */
@Repository
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class FanTurnPersistenceAdapter implements FanTurnPort {

    private final JdbcClient jdbc;

    @Override
    public void take(UserId userId) {
        jdbc.sql("SELECT pg_advisory_xact_lock(hashtextextended(:key, 0))").param("key", "discovery:" + userId.value())
                .query((row, n) -> true).single();
    }
}
