package com.gresk.modules.venue.api;

/** Una forma de montar la sala y cuánta gente cabe así. */
public record VenueCapacityView(String code, String label, int maxCapacity) {}
