package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.port.out.AiUsageRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Va por SQL porque sumar en la base de datos es lo que evita que dos correos a la vez se pisen. */
@Repository
@RequiredArgsConstructor
public class AiUsagePersistenceAdapter implements AiUsageRepository {

    private final JdbcClient jdbc;

    @Override
    @Transactional(readOnly = true)
    public long tokensUsed(PromoterId promoterId, LocalDate day) {
        return jdbc.sql("SELECT tokens FROM ai_usage WHERE promoter_id = ? AND day = ?").param(promoterId.value()).param(day)
                .query(Long.class).optional().orElse(0L);
    }

    @Override
    @Transactional
    public void add(PromoterId promoterId, LocalDate day, long tokens) {
        jdbc.sql("""
                INSERT INTO ai_usage (promoter_id, day, calls, tokens) VALUES (?, ?, 1, ?)
                ON CONFLICT (promoter_id, day) DO UPDATE SET calls = ai_usage.calls + 1, tokens = ai_usage.tokens + EXCLUDED.tokens
                """).param(promoterId.value()).param(day).param(tokens).update();
    }
}
