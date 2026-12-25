package com.gresk.modules.event.infrastructure.web.dto;

import java.time.Instant;

/** @param genre los géneros en una línea; {@code null} si no tiene */
public record CalendarEventResponse(String id, String title, Instant eventDate, String status, int soldPercentage, String genre,
                                    String city, String venue) {}
