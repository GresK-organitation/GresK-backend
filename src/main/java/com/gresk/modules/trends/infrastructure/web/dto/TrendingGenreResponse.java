package com.gresk.modules.trends.infrastructure.web.dto;

/** @param growthPercent -100 si ya no hay ninguno y 100 si antes no había */
public record TrendingGenreResponse(String genre, long currentCount, long previousCount, double growthPercent) {}
