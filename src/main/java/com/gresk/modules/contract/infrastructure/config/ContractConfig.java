package com.gresk.modules.contract.infrastructure.config;

import com.gresk.modules.contract.domain.port.out.AuditTrailRepository;
import com.gresk.modules.contract.domain.port.out.ClauseTemplateRepository;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.contract.domain.service.ContractTemplateFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ContractConfig {

    @Bean
    ContractHistory contractHistory(AuditTrailRepository trail) {
        return new ContractHistory(trail);
    }

    @Bean
    ContractTemplateFactory contractTemplateFactory(ClauseTemplateRepository clauses) {
        return new ContractTemplateFactory(clauses);
    }
}
