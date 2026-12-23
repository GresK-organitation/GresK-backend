package com.gresk.modules.logistics.infrastructure.persistence.mapper;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import com.gresk.modules.logistics.infrastructure.persistence.entity.EmergencyContactEmbeddable;
import com.gresk.modules.logistics.infrastructure.persistence.entity.PointOfInterestEmbeddable;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TourEntity;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TourLegEmbeddable;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Coordinates;
import org.springframework.stereotype.Component;

@Component
public class TourEntityMapper {

    public Tour toDomain(TourEntity entity) {
        return Tour.reconstitute(new TourId(entity.getId()), PromoterId.of(entity.getPromoterId()), ArtistId.of(entity.getArtistId()),
                new TourDetails(entity.getName(), entity.getStartDate(), entity.getEndDate(), entity.getNotes()), entity.getStatus(),
                entity.getLegs().stream().map(leg -> new TourLeg(leg.getBookingId(), leg.getSequenceOrder(), leg.getShowDate(),
                        leg.getVenueName(), leg.getVenueCity())).toList(),
                entity.getEmergencyContacts().stream().map(contact -> new EmergencyContact(contact.getName(), contact.getRole(),
                        contact.getPhone(), contact.getNotes())).toList(),
                entity.getPointsOfInterest().stream().map(TourEntityMapper::toDomain).toList(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public TourEntity toEntity(Tour tour) {
        TourDetails details = tour.getDetails();
        TourEntity entity = TourEntity.builder()
                .id(tour.getId().value()).promoterId(tour.getPromoterId().value()).artistId(tour.getArtistId().value())
                .name(details.name()).startDate(details.startDate()).endDate(details.endDate()).status(tour.getStatus()).notes(details.notes())
                .createdAt(tour.getCreatedAt()).updatedAt(tour.getUpdatedAt())
                .build();
        for (TourLeg leg : tour.getLegs()) {
            entity.getLegs().add(new TourLegEmbeddable(leg.bookingId(), leg.sequenceOrder(), leg.showDate(), leg.venueName(), leg.venueCity()));
        }
        for (EmergencyContact contact : tour.getEmergencyContacts()) {
            entity.getEmergencyContacts().add(new EmergencyContactEmbeddable(contact.name(), contact.role(), contact.phone(), contact.notes(),
                    entity.getEmergencyContacts().size()));
        }
        for (PointOfInterest place : tour.getPointsOfInterest()) {
            Coordinates coordinates = place.coordinates();
            entity.getPointsOfInterest().add(new PointOfInterestEmbeddable(place.name(), place.category(), place.address(),
                    coordinates == null ? null : coordinates.latitude(), coordinates == null ? null : coordinates.longitude(), place.notes(),
                    entity.getPointsOfInterest().size()));
        }
        return entity;
    }

    private static PointOfInterest toDomain(PointOfInterestEmbeddable place) {
        Coordinates coordinates = place.getLatitude() == null || place.getLongitude() == null
                ? null : new Coordinates(place.getLatitude(), place.getLongitude());
        return new PointOfInterest(place.getName(), place.getCategory(), place.getAddress(), coordinates, place.getNotes());
    }
}
