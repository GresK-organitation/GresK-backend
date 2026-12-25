package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** La fecha choca con la exclusividad de otras reservas del mismo artista. La respuesta lleva sus ids. */
public class TerritorialExclusivityConflictException extends ConflictException {

    private final List<UUID> conflictingBookingIds;

    public TerritorialExclusivityConflictException(List<UUID> conflictingBookingIds) {
        super("TERRITORIAL_EXCLUSIVITY_CONFLICT",
                "La fecha choca con la exclusividad territorial de " + conflictingBookingIds.size() + " reserva(s)",
                conflictingBookingIds.size());
        this.conflictingBookingIds = List.copyOf(conflictingBookingIds);
    }

    @Override
    public Map<String, Object> getDetails() {
        return Map.of("conflictingBookingIds", conflictingBookingIds);
    }
}
