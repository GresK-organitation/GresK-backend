package com.gresk.modules.email.infrastructure.config;

import com.gresk.modules.email.domain.model.valueobject.AiPolicy;
import com.gresk.modules.email.domain.service.AttachmentClassifier;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.modules.email.domain.service.DraftGenerationService;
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
    AiPolicy aiPolicy(EmailAiProperties properties) {
        return properties.toPolicy();
    }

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
}
