package com.gresk.modules.overview.infrastructure.web.dto;

import java.time.Instant;
import java.util.UUID;

/** @param classification {@code null} si todavía no se ha clasificado */
public record EmailSummaryResponse(UUID id, String subject, String fromName, String fromAddress, String classification, String processingStatus,
                                   Instant receivedAt) {}
