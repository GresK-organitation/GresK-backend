package com.gresk.modules.booking.application.command;

import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneBlueprint;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * @param exclusivity          {@code null} si no la hay
 * @param forceIgnoreConflicts reservar aunque choque con la exclusividad de otra fecha
 */
public record CreateHoldCommand(UUID promoterId, UUID artistId, VenueRef venue, Instant eventDate, BookingStatus holdLevel,
                                Instant holdExpiresAt, List<MilestoneBlueprint> milestones, TerritorialExclusivity exclusivity,
                                String notes, boolean forceIgnoreConflicts) {}
