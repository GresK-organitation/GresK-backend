package com.gresk.modules.discovery.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.List;

/** Las reglas de los votos de «Bring Them»; ver {@link com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy}. */
@ConfigurationProperties(prefix = "gresk.demand-vote")
public record DemandVoteProperties(@DefaultValue({"25", "50", "100", "250"}) List<Integer> cityThresholds,
                                   @DefaultValue("10") int dailyVoteCapPerUser,
                                   @DefaultValue("28") int heatmapWindowDays) {}
