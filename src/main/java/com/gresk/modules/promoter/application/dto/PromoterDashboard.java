package com.gresk.modules.promoter.application.dto;

import com.gresk.modules.promoter.domain.model.PromoterStats;

/**
 * @param leadsInMyCity      artistas pedidos por los fans de su ciudad
 * @param newVotesLast7Days  votos de esa ciudad en la última semana
 */
public record PromoterDashboard(PromoterProfile profile, PromoterStats stats, long leadsInMyCity, long newVotesLast7Days) {}
