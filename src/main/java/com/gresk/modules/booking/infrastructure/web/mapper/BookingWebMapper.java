package com.gresk.modules.booking.infrastructure.web.mapper;

import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.dto.VenueSchedule;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.Milestone;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneStatus;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.Territory;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.modules.booking.infrastructure.web.dto.BookingResponse;
import com.gresk.modules.booking.infrastructure.web.dto.BookingResponse.MilestoneResponse;
import com.gresk.modules.booking.infrastructure.web.dto.DaySheetResponse;
import com.gresk.modules.booking.infrastructure.web.dto.DaySheetResponse.DaySheetEntryResponse;
import com.gresk.modules.booking.infrastructure.web.dto.TerritorialConflictResponse;
import com.gresk.modules.booking.infrastructure.web.dto.TimelineEntryResponse;
import com.gresk.modules.booking.infrastructure.web.dto.VenueGanttRowResponse;
import com.gresk.modules.booking.infrastructure.web.dto.VenueGanttRowResponse.GanttBarResponse;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class BookingWebMapper {

    /** Lo que ocupa una reserva en el gantt: no se sabe cuánto dura el concierto. */
    private static final Duration BAR_DURATION = Duration.ofHours(4);

    public BookingResponse toResponse(BookingDetails details) {
        Booking booking = details.booking();
        VenueRef venue = booking.getVenue();
        Optional<TerritorialExclusivity> exclusivity = Optional.ofNullable(booking.getExclusivity());
        Optional<Territory> exclusive = exclusivity.map(TerritorialExclusivity::territory);
        return new BookingResponse(booking.getId().value(), booking.getPromoterId().value(), booking.getArtistId(), details.artistName(),
                venue.venueId(), venue.name(), venue.territory().country(), venue.territory().region(), venue.territory().city(),
                venue.territory().radiusKm(), booking.getEventDate(), booking.getStatus(), booking.getHoldExpiresAt(),
                booking.getMilestones().stream().map(BookingWebMapper::toResponse).toList(),
                booking.getDaySheet() == null ? null : toResponse(booking.getDaySheet()),
                exclusive.map(Territory::country).orElse(null), exclusive.map(Territory::region).orElse(null),
                exclusive.map(Territory::city).orElse(null), exclusive.map(Territory::radiusKm).orElse(null),
                exclusivity.map(TerritorialExclusivity::daysBefore).orElse(null),
                exclusivity.map(TerritorialExclusivity::daysAfter).orElse(null),
                booking.getLinkedEventId(), booking.getLinkedContractId(), booking.getNotes(), booking.getCreatedAt(), booking.getUpdatedAt());
    }

    public DaySheetResponse toResponse(DaySheet daySheet) {
        return new DaySheetResponse(daySheet.showDate(), daySheet.entries().stream()
                .map(entry -> new DaySheetEntryResponse(entry.time(), entry.type(), entry.label(), entry.notes())).toList());
    }

    public TerritorialConflictResponse toConflict(Booking booking) {
        return new TerritorialConflictResponse(booking.getId().value(), booking.getVenue().name(), booking.getEventDate());
    }

    public TimelineEntryResponse toTimelineEntry(Booking booking) {
        List<Milestone> pending = booking.getMilestones().stream().filter(milestone -> milestone.status() == MilestoneStatus.PENDING)
                .sorted(Comparator.comparing(Milestone::dueDate)).toList();
        return new TimelineEntryResponse(booking.getId().value(), booking.getVenue().name(), booking.getEventDate(), booking.getStatus(),
                pending.size(), pending.isEmpty() ? null : pending.getFirst().title());
    }

    public VenueGanttRowResponse toResponse(VenueSchedule schedule) {
        return new VenueGanttRowResponse(schedule.venueId(), schedule.venueName(), schedule.bookings().stream()
                .map(details -> toBar(details.booking(), details.artistName())).toList());
    }

    private static GanttBarResponse toBar(Booking booking, String artistName) {
        return new GanttBarResponse(booking.getId().value(), artistName, booking.getEventDate(),
                booking.getEventDate().plus(BAR_DURATION), booking.getStatus());
    }

    private static MilestoneResponse toResponse(Milestone milestone) {
        return new MilestoneResponse(milestone.id(), milestone.type(), milestone.title(), milestone.offsetDays(), milestone.dueDate(),
                milestone.status(), milestone.completedAt(), milestone.notes());
    }
}
