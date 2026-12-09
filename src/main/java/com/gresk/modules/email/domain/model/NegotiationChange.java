package com.gresk.modules.email.domain.model;

import java.time.Instant;
import java.util.UUID;

/** Cambio detectado en una condición: de qué valor a cuál, en qué email y cuándo. */
public record NegotiationChange(String termKey, String label, String from, String to,
                                UUID emailId, Instant at, String note) {}
