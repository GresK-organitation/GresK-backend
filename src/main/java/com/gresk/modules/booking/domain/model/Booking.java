package com.gresk.modules.booking.domain.model;

import com.gresk.modules.booking.domain.exception.HoldExpirationRequiredException;
import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;
import com.gresk.modules.booking.domain.exception.InvalidBookingException;
import com.gresk.modules.booking.domain.exception.InvalidBookingStatusTransitionException;
import com.gresk.modules.booking.domain.exception.MilestoneNotFoundException;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.Milestone;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneBlueprint;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.shared.domain.id.PromoterId;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * Una fecha reservada para un artista en un recinto, con sus hitos y, si hace falta, su exclusividad territorial y la hoja de ruta
 * del día. Empieza como opción y se confirma, se cancela o caduca.
 */
@Getter
public final class Booking {

    /** Las fechas de la hoja de ruta son las del recinto. */
    private static final ZoneId VENUE_ZONE = ZoneId.of("Europe/Madrid");

    private final BookingId id;
    private final PromoterId promoterId;
    private final UUID artistId;
    private final VenueRef venue;
    /** {@code null} si no la hay. */
    private final TerritorialExclusivity exclusivity;
    /** {@code null} si no está enlazada. */
    private final UUID linkedEventId;
    /** {@code null} si no está enlazada. */
    private final UUID linkedContractId;
    private final Instant createdAt;

    private Instant eventDate;
    private BookingStatus status;
    /** {@code null} una vez confirmada. */
    private Instant holdExpiresAt;
    private List<Milestone> milestones;
    /** {@code null} si aún no la tiene. */
    private DaySheet daySheet;
    private String notes;
    private Instant updatedAt;

    @Builder(builderMethodName = "reconstitute", access = AccessLevel.PUBLIC)
    private Booking(BookingId id, PromoterId promoterId, UUID artistId, VenueRef venue, TerritorialExclusivity exclusivity,
                    UUID linkedEventId, UUID linkedContractId, Instant createdAt, Instant eventDate, BookingStatus status,
                    Instant holdExpiresAt, List<Milestone> milestones, DaySheet daySheet, String notes, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.artistId = artistId;
        this.venue = venue;
        this.exclusivity = exclusivity;
        this.linkedEventId = linkedEventId;
        this.linkedContractId = linkedContractId;
        this.createdAt = createdAt;
        this.eventDate = eventDate;
        this.status = status;
        this.holdExpiresAt = holdExpiresAt;
        this.milestones = List.copyOf(milestones);
        this.daySheet = daySheet;
        this.notes = notes;
        this.updatedAt = updatedAt;
    }

    public static Booking create(PromoterId promoterId, UUID artistId, VenueRef venue, Instant eventDate, BookingStatus initialStatus,
                                 Instant holdExpiresAt, List<MilestoneBlueprint> milestones, TerritorialExclusivity exclusivity,
                                 String notes) {
        if (artistId == null) throw new InvalidBookingDataException("Indica el artista");
        if (venue == null) throw new InvalidBookingDataException("Indica el recinto");
        if (eventDate == null) throw new InvalidBookingDataException("Indica la fecha");
        if (initialStatus == null || !initialStatus.isHold()) {
            throw new InvalidBookingException("Una reserva empieza siempre como primera o segunda opción");
        }
        requireFuture(holdExpiresAt);
        Instant now = Instant.now();
        return new Booking(BookingId.generate(), promoterId, artistId, venue, exclusivity, null, null, now, eventDate, initialStatus,
                holdExpiresAt, milestones.stream().map(blueprint -> Milestone.schedule(blueprint, eventDate)).toList(), null, notes, now);
    }

    public void promoteToSecondHold(Instant newHoldExpiresAt) {
        requireTransition(BookingStatus.HOLD_2);
        requireFuture(newHoldExpiresAt);
        status = BookingStatus.HOLD_2;
        holdExpiresAt = newHoldExpiresAt;
        touch();
    }

    public void confirm() {
        requireTransition(BookingStatus.CONFIRMED);
        status = BookingStatus.CONFIRMED;
        holdExpiresAt = null;
        touch();
    }

    public void cancel(String reason) {
        requireTransition(BookingStatus.CANCELLED);
        status = BookingStatus.CANCELLED;
        addNote(reason);
        touch();
    }

    public void expire() {
        requireTransition(BookingStatus.EXPIRED);
        status = BookingStatus.EXPIRED;
        touch();
    }

    public boolean hasExpiredHold(Instant now) {
        return status.isHold() && holdExpiresAt != null && !holdExpiresAt.isAfter(now);
    }

    /** Mueve también los hitos que no estén hechos y la hoja de ruta. */
    public void reschedule(Instant newEventDate, String reason) {
        if (status.isTerminal()) throw new InvalidBookingException("Esta reserva ya está cerrada y no se puede cambiar de fecha");
        if (newEventDate == null) throw new InvalidBookingDataException("Indica la fecha nueva");
        eventDate = newEventDate;
        milestones = milestones.stream().map(milestone -> milestone.reschedule(newEventDate)).toList();
        if (daySheet != null) daySheet = new DaySheet(LocalDate.ofInstant(newEventDate, VENUE_ZONE), daySheet.entries());
        addNote(reason);
        touch();
    }

    public void completeMilestone(UUID milestoneId, String notes) {
        changeMilestone(milestoneId, milestone -> milestone.complete(notes));
    }

    public void skipMilestone(UUID milestoneId, String reason) {
        changeMilestone(milestoneId, milestone -> milestone.skip(reason));
    }

    public void assignDaySheet(DaySheet newDaySheet) {
        if (status.isTerminal()) throw new InvalidBookingException("Esta reserva ya está cerrada y no admite hoja de ruta");
        daySheet = newDaySheet;
        touch();
    }

    /** Si las dos fechas se estorban, por la exclusividad de esta reserva o por la que pide la otra ({@code null} si ninguna). */
    public boolean conflictsWith(VenueRef otherVenue, Instant otherDate, TerritorialExclusivity otherExclusivity) {
        return otherExclusivity != null && otherExclusivity.covers(otherDate, venue.territory(), eventDate)
                || exclusivity != null && exclusivity.covers(eventDate, otherVenue.territory(), otherDate);
    }

    private void changeMilestone(UUID milestoneId, UnaryOperator<Milestone> change) {
        if (milestones.stream().noneMatch(milestone -> milestone.id().equals(milestoneId))) throw new MilestoneNotFoundException(milestoneId);
        milestones = milestones.stream().map(milestone -> milestone.id().equals(milestoneId) ? change.apply(milestone) : milestone).toList();
        touch();
    }

    private void requireTransition(BookingStatus target) {
        if (!status.canTransitionTo(target)) throw new InvalidBookingStatusTransitionException(status, target);
    }

    private static void requireFuture(Instant holdExpiresAt) {
        if (holdExpiresAt == null || !holdExpiresAt.isAfter(Instant.now())) throw new HoldExpirationRequiredException();
    }

    private void addNote(String text) {
        if (text == null || text.isBlank()) return;
        notes = notes == null || notes.isBlank() ? text : notes + " | " + text;
    }

    private void touch() {
        updatedAt = Instant.now();
    }
}
