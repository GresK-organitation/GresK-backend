package com.gresk.modules.venue.domain.model;

import com.gresk.shared.domain.id.PromoterId;

import java.util.UUID;

/** Quién da de alta o edita una sala: una promotora o el equipo de Gresk ({@code admin}). */
public record VenueEditor(UUID id, boolean admin) {

    boolean isPromoter(PromoterId promoter) {
        return !admin && promoter != null && promoter.value().equals(id);
    }
}
