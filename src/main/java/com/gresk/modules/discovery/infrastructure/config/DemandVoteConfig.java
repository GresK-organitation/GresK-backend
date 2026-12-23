package com.gresk.modules.discovery.infrastructure.config;

import com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DemandVoteProperties.class)
public class DemandVoteConfig {

    @Bean
    public DemandVotePolicy demandVotePolicy(DemandVoteProperties props) {
        return new DemandVotePolicy(props.cityThresholds(), props.dailyVoteCapPerUser(), props.heatmapWindowDays(),
                props.defaultCountryCode());
    }
}
