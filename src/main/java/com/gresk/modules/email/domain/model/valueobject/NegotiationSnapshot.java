package com.gresk.modules.email.domain.model.valueobject;

import java.util.List;

/** Cómo ve la IA una negociación después de leer el hilo. */
public record NegotiationSnapshot(String summary, NegotiationStatus status, List<NegotiationTerm> terms, List<NegotiationChange> changes,
                                  List<String> openPoints) {}
