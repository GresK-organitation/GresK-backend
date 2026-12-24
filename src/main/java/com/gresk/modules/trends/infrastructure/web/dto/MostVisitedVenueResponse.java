package com.gresk.modules.trends.infrastructure.web.dto;

/** @param attendeeCount entradas vendidas, usadas o no */
public record MostVisitedVenueResponse(String venueName, long attendeeCount, long eventCount) {}
