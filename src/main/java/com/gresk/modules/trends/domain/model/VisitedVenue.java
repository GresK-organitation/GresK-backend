package com.gresk.modules.trends.domain.model;

/** Una sala, las entradas vendidas en ella y en cuántos conciertos. */
public record VisitedVenue(String venueName, long attendeeCount, long eventCount) {}
