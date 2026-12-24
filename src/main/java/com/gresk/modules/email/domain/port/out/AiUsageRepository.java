package com.gresk.modules.email.domain.port.out;

import com.gresk.shared.domain.id.PromoterId;

import java.time.LocalDate;

/** Tokens de Claude que gasta cada promotora cada día. */
public interface AiUsageRepository {

    long tokensUsed(PromoterId promoterId, LocalDate day);

    /** Suma sin leer antes: dos correos a la vez no se pisan. */
    void add(PromoterId promoterId, LocalDate day, long tokens);
}
