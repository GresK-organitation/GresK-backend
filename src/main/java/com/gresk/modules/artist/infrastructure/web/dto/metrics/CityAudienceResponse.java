package com.gresk.modules.artist.infrastructure.web.dto.metrics;

public record CityAudienceResponse(String city, String country, Integer audienceScore, String source) {}
