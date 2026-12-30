package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.AiBadResponseException;
import com.gresk.modules.email.domain.exception.AiLimitReachedException;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import com.gresk.modules.email.domain.model.valueobject.AiPolicy;
import com.gresk.modules.email.domain.port.out.AiUsageRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.function.Supplier;

/** Lo que puede gastar cada promotora al día en Claude. */
@Component
@RequiredArgsConstructor
class AiBudget {

    static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final AiUsageRepository usage;
    private final AiPolicy policy;

    /**
     * Llama a la IA y apunta lo que ha costado, también si la respuesta no sirve. El límite se mira antes: la última llamada del día puede pasarse.
     *
     * @throws AiLimitReachedException si ya ha gastado lo de hoy; no se llama
     */
    <T> T spend(PromoterId promoterId, Supplier<AiAnswer<T>> call) {
        LocalDate today = LocalDate.now(ZONE);
        if (usage.tokensUsed(promoterId, today) >= policy.dailyTokensPerPromoter()) throw new AiLimitReachedException();
        try {
            AiAnswer<T> answer = call.get();
            usage.add(promoterId, today, answer.tokens());
            return answer.content();
        } catch (AiBadResponseException e) {
            usage.add(promoterId, today, e.tokens());
            throw e;
        }
    }

    /** Cuándo vuelve a haber. */
    static Instant renewsAt() {
        return LocalDate.now(ZONE).plusDays(1).atStartOfDay(ZONE).toInstant();
    }
}
