package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.AiPolicy;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;
import com.gresk.modules.email.domain.port.out.AiEmailProcessorPort;
import com.gresk.modules.email.domain.port.out.LocalEmailClassifierPort;
import com.gresk.modules.email.domain.service.RuleBasedClassifier;
import com.gresk.shared.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Clasifica un correo empezando por lo que no cuesta: primero unas reglas, después un modelo local y solo si hace falta Claude, que es el único
 * que saca los datos del texto. Si Claude no está, se queda con lo que dijeran las otras dos capas.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class EmailAnalyzer {

    /** Tipos que siempre pasan por Claude: lo que importa no es saber qué son, sino los datos que traen. */
    private static final Set<EmailClassification> NEED_EXTRACTION = Set.of(EmailClassification.RIDER, EmailClassification.CAMBIO,
            EmailClassification.CONTINUATION, EmailClassification.LIQUIDACION, EmailClassification.FACTURA);

    private final RuleBasedClassifier rules;
    private final LocalEmailClassifierPort local;
    private final AiEmailProcessorPort claude;
    private final AiBudget budget;
    private final AiPolicy policy;

    EmailAnalysis analyze(EmailMessage email) {
        ClassificationResult best = rules.classify(email);
        if (!best.meetsThreshold(policy.confidenceThreshold())) {
            ClassificationResult byRules = best;
            best = local.classify(email).filter(answer -> answer.confidence() > byRules.confidence()).orElse(byRules);
        }
        if (best.meetsThreshold(policy.confidenceThreshold()) && !NEED_EXTRACTION.contains(best.classification())) {
            return EmailAnalysis.complete(EmailProcessingResult.classificationOnly(best));
        }
        try {
            return EmailAnalysis.complete(budget.spend(email.getPromoterId(), () -> claude.process(email)));
        } catch (DomainException e) {
            log.warn("No se ha podido analizar el correo {}: {}", email.getId(), e.getCode());
            return EmailAnalysis.incomplete(best, ProcessingFailure.of(e));
        }
    }
}
