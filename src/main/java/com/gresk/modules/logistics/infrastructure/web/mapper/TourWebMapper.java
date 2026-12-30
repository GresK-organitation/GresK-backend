package com.gresk.modules.logistics.infrastructure.web.mapper;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.infrastructure.web.dto.EmergencyContactResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.PointOfInterestResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.TourBookResponse;
import com.gresk.modules.logistics.infrastructure.web.dto.TourResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TourWebMapper {

    public TourResponse toResponse(Tour tour) {
        TourDetails details = tour.getDetails();
        return new TourResponse(tour.getId().value(), tour.getPromoterId().value(), tour.getArtistId().value(), details.name(),
                details.startDate(), details.endDate(), tour.getStatus(),
                tour.getLegs().stream().map(leg -> new TourResponse.Leg(leg.bookingId(), leg.sequenceOrder(), leg.showDate(), leg.venueName(),
                        leg.venueCity())).toList(),
                contacts(tour), places(tour), details.notes(), tour.getCreatedAt(), tour.getUpdatedAt());
    }

    public TourBookResponse toResponse(TourBook book) {
        Tour tour = book.tour();
        TourDetails details = tour.getDetails();
        return new TourBookResponse(tour.getId().value(), details.name(), tour.getArtistId().value(), details.startDate(), details.endDate(),
                contacts(tour), places(tour),
                book.documentAlerts().stream().map(alert -> new TourBookResponse.DocumentAlert(alert.travelerName(), alert.documentType(),
                        alert.expiryDate())).toList(),
                book.days().stream().map(TourWebMapper::toResponse).toList());
    }

    private static TourBookResponse.Day toResponse(TourBook.Day day) {
        HotelStay hotel = day.hotel();
        return new TourBookResponse.Day(day.date(), day.venueName(), day.venueCity(),
                day.schedule().stream().map(line -> new TourBookResponse.ScheduleLine(line.time(), line.type(), line.label(), line.notes())).toList(),
                day.transport().stream().map(TourWebMapper::toResponse).toList(),
                hotel == null ? null : new TourBookResponse.Hotel(hotel.hotelName(), hotel.hotelAddress(), hotel.checkInDate(), hotel.checkOutDate()));
    }

    private static TourBookResponse.Transport toResponse(TourBook.Transport trip) {
        ItinerarySegment segment = trip.segment();
        return new TourBookResponse.Transport(segment.type(), segment.departureAt(), segment.departureLocation(), segment.arrivalAt(),
                segment.arrivalLocation(), segment.carrierOrOperator(), segment.segmentCode(), segment.confirmationReference(), trip.travelerNames());
    }

    private static List<EmergencyContactResponse> contacts(Tour tour) {
        return tour.getEmergencyContacts().stream()
                .map(contact -> new EmergencyContactResponse(contact.name(), contact.role(), contact.phone(), contact.notes())).toList();
    }

    private static List<PointOfInterestResponse> places(Tour tour) {
        return tour.getPointsOfInterest().stream().map(place -> new PointOfInterestResponse(place.name(), place.category(), place.address(),
                place.coordinates() == null ? null : place.coordinates().latitude(),
                place.coordinates() == null ? null : place.coordinates().longitude(), place.notes())).toList();
    }
}
