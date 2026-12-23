package com.gresk.modules.booking.infrastructure.persistence.mapper;

import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.BookingId;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetEntry;
import com.gresk.modules.booking.domain.model.valueobject.Milestone;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.Territory;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.modules.booking.infrastructure.persistence.entity.BookingDaySheetEntryEntity;
import com.gresk.modules.booking.infrastructure.persistence.entity.BookingEntity;
import com.gresk.modules.booking.infrastructure.persistence.entity.BookingMilestoneEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BookingEntityMapper {

    public Booking toDomain(BookingEntity entity) {
        Territory venueTerritory = new Territory(entity.getVenueCountry(), entity.getVenueRegion(), entity.getVenueCity(),
                entity.getVenueRadiusKm());
        return Booking.reconstitute()
                .id(new BookingId(entity.getId())).promoterId(PromoterId.of(entity.getPromoterId())).artistId(entity.getArtistId())
                .venue(new VenueRef(entity.getVenueId(), entity.getVenueName(), venueTerritory))
                .exclusivity(exclusivity(entity))
                .linkedEventId(entity.getLinkedEventId()).linkedContractId(entity.getLinkedContractId())
                .eventDate(entity.getEventDate()).status(entity.getStatus()).holdExpiresAt(entity.getHoldExpiresAt())
                .milestones(entity.getMilestones().stream().map(BookingEntityMapper::toDomain).toList())
                .daySheet(daySheet(entity))
                .notes(entity.getNotes()).createdAt(entity.getCreatedAt()).updatedAt(entity.getUpdatedAt())
                .build();
    }

    public BookingEntity toEntity(Booking booking) {
        VenueRef venue = booking.getVenue();
        BookingEntity.BookingEntityBuilder entity = BookingEntity.builder()
                .id(booking.getId().value()).promoterId(booking.getPromoterId().value()).artistId(booking.getArtistId())
                .venueId(venue.venueId()).venueName(venue.name())
                .venueCountry(venue.territory().country()).venueRegion(venue.territory().region())
                .venueCity(venue.territory().city()).venueRadiusKm(venue.territory().radiusKm())
                .linkedEventId(booking.getLinkedEventId()).linkedContractId(booking.getLinkedContractId())
                .eventDate(booking.getEventDate()).status(booking.getStatus()).holdExpiresAt(booking.getHoldExpiresAt())
                .notes(booking.getNotes()).createdAt(booking.getCreatedAt()).updatedAt(booking.getUpdatedAt());
        TerritorialExclusivity exclusivity = booking.getExclusivity();
        if (exclusivity != null) {
            entity.exclusivityCountry(exclusivity.territory().country()).exclusivityRegion(exclusivity.territory().region())
                    .exclusivityCity(exclusivity.territory().city()).exclusivityRadiusKm(exclusivity.territory().radiusKm())
                    .exclusivityDaysBefore(exclusivity.daysBefore()).exclusivityDaysAfter(exclusivity.daysAfter());
        }
        DaySheet daySheet = booking.getDaySheet();
        if (daySheet != null) entity.daySheetShowDate(daySheet.showDate());
        BookingEntity result = entity.build();
        booking.getMilestones().forEach(milestone -> result.getMilestones().add(toEntity(milestone, result)));
        if (daySheet != null) {
            for (DaySheetEntry entry : daySheet.entries()) {
                result.getDaySheetEntries().add(toEntity(entry, result.getDaySheetEntries().size(), result));
            }
        }
        return result;
    }

    private static TerritorialExclusivity exclusivity(BookingEntity entity) {
        if (entity.getExclusivityCountry() == null) return null;
        Territory territory = new Territory(entity.getExclusivityCountry(), entity.getExclusivityRegion(), entity.getExclusivityCity(),
                entity.getExclusivityRadiusKm());
        return new TerritorialExclusivity(territory, entity.getExclusivityDaysBefore(), entity.getExclusivityDaysAfter());
    }

    private static DaySheet daySheet(BookingEntity entity) {
        if (entity.getDaySheetShowDate() == null) return null;
        return new DaySheet(entity.getDaySheetShowDate(), entity.getDaySheetEntries().stream()
                .map(entry -> new DaySheetEntry(entry.getEntryTime(), entry.getType(), entry.getLabel(), entry.getNotes())).toList());
    }

    private static Milestone toDomain(BookingMilestoneEntity entity) {
        return new Milestone(entity.getId(), entity.getType(), entity.getTitle(), entity.getOffsetDays(), entity.getDueDate(),
                entity.getStatus(), entity.getCompletedAt(), entity.getNotes());
    }

    private static BookingMilestoneEntity toEntity(Milestone milestone, BookingEntity booking) {
        return BookingMilestoneEntity.builder()
                .id(milestone.id()).booking(booking).type(milestone.type()).title(milestone.title()).offsetDays(milestone.offsetDays())
                .dueDate(milestone.dueDate()).status(milestone.status()).completedAt(milestone.completedAt()).notes(milestone.notes())
                .build();
    }

    private static BookingDaySheetEntryEntity toEntity(DaySheetEntry entry, int position, BookingEntity booking) {
        return BookingDaySheetEntryEntity.builder()
                .id(UUID.randomUUID()).booking(booking).entryTime(entry.time()).type(entry.type()).label(entry.label())
                .notes(entry.notes()).sortOrder(position)
                .build();
    }
}
