package com.gresk.modules.email.infrastructure.adapter.ai;

import com.gresk.modules.email.domain.model.valueobject.AiPolicy;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Los valores se explican en {@link AiPolicy}. */
@ConfigurationProperties(prefix = "gresk.email.ai")
public record EmailAiProperties(
        @DefaultValue("0.85") double confidenceThreshold,
        @DefaultValue("3") int maxAttempts,
        @DefaultValue("300000") long dailyTokensPerPromoter
) {
    public AiPolicy toPolicy() {
        return new AiPolicy(confidenceThreshold, maxAttempts, dailyTokensPerPromoter);
    }
}
