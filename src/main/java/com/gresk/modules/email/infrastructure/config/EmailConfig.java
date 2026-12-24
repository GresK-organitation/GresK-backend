package com.gresk.modules.email.infrastructure.config;

import com.gresk.modules.email.domain.port.out.AiEmailProcessorPort;
import com.gresk.modules.email.domain.port.out.LocalEmailClassifierPort;
import com.gresk.modules.email.domain.service.AttachmentClassifier;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.modules.email.domain.service.DraftGenerationService;
import com.gresk.modules.email.domain.service.EmailClassificationPipeline;
import com.gresk.modules.email.domain.service.RiderVersioningService;
import com.gresk.modules.email.domain.service.RuleBasedClassifier;
import com.gresk.modules.email.infrastructure.adapter.ai.EmailAiProperties;
import com.gresk.modules.email.infrastructure.adapter.gmail.GmailProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({EmailAiProperties.class, GmailProperties.class})
public class EmailConfig {

    @Bean
    RuleBasedClassifier ruleBasedClassifier() {
        return new RuleBasedClassifier();
    }

    @Bean
    AttachmentClassifier attachmentClassifier() {
        return new AttachmentClassifier();
    }

    @Bean
    AttachmentPolicy attachmentPolicy() {
        return new AttachmentPolicy();
    }

    @Bean
    DraftGenerationService draftGenerationService() {
        return new DraftGenerationService();
    }

    @Bean
    RiderVersioningService riderVersioningService() {
        return new RiderVersioningService();
    }

    /**
     * El pipeline se construye aquí (y no con anotaciones de estereotipo)
     * para que el dominio no dependa de la configuración de infraestructura.
     */
    @Bean
    public EmailClassificationPipeline emailClassificationPipeline(RuleBasedClassifier ruleClassifier,
                                                                   LocalEmailClassifierPort localClassifier,
                                                                   AiEmailProcessorPort aiProcessor,
                                                                   EmailAiProperties properties) {
        return new EmailClassificationPipeline(
                ruleClassifier, localClassifier, aiProcessor, properties.confidenceThreshold());
    }
}
