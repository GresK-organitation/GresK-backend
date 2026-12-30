package com.gresk.modules.email.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Los correos de un evento de un vistazo. Es la respuesta de la API tal cual. */
public record EventEmailSummary(UUID eventId, String eventName, int emailCount, Instant lastEmailAt, int pendingActions,
                                Map<String, Integer> classificationCounts, Map<String, String> keyEntities, Integer riderVersion,
                                Instant riderLastUpdated, List<String> riderPendingItems, int pendingDrafts) {}
