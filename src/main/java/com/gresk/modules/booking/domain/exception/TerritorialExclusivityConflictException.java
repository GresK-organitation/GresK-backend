package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TerritorialExclusivityConflictException extends ConflictException {

    private final List<UUID> conflictingBookingIds;

    public TerritorialExclusivityConflictException(List<UUID> conflictingBookingIds) {
        super("TERRITORIAL_EXCLUSIVITY_CONFLICT",
                "Territorial exclusivity conflict with " + conflictingBookingIds.size() + " existing booking(s)",
                conflictingBookingIds.size());
        this.conflictingBookingIds = conflictingBookingIds;
    }

    public List<UUID> getConflictingBookingIds() {
        return conflictingBookingIds;
    }

    @Override
    public Map<String, Object> getDetails() {
        return Map.of("conflictingBookingIds", conflictingBookingIds);
    }
}
