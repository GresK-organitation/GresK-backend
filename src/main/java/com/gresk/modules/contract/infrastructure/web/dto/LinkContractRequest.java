package com.gresk.modules.contract.infrastructure.web.dto;

import java.util.UUID;

/** Indica exactamente una opción: {@code showId} o {@code general=true}. */
public record LinkContractRequest(UUID showId, Boolean general) {}
