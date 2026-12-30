package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.SegmentType;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/** @param documentAlerts documentos que caducan antes de que acabe la gira */
public record TourBookResponse(UUID tourId, String tourName, UUID artistId, LocalDate startDate, LocalDate endDate,
                               List<EmergencyContactResponse> emergencyContacts, List<PointOfInterestResponse> pointsOfInterest,
                               List<DocumentAlert> documentAlerts, List<Day> days) {

    @Schema(name = "TourBookDocumentAlertResponse")
    public record DocumentAlert(String travelerName, IdentityDocumentType documentType, LocalDate expiryDate) {}

    /** @param hotel {@code null} si esa noche no hay ninguno */
    @Schema(name = "TourBookDayResponse")
    public record Day(LocalDate date, String venueName, String venueCity, List<ScheduleLine> schedule, List<Transport> transport, Hotel hotel) {}

    @Schema(name = "TourBookScheduleLineResponse")
    public record ScheduleLine(LocalTime time, String type, String label, String notes) {}

    @Schema(name = "TourBookTransportResponse")
    public record Transport(SegmentType type, Instant departureAt, String departureLocation, Instant arrivalAt, String arrivalLocation,
                            String carrierOrOperator, String segmentCode, String confirmationReference, List<String> travelerNames) {}

    @Schema(name = "TourBookHotelResponse")
    public record Hotel(String hotelName, String hotelAddress, LocalDate checkInDate, LocalDate checkOutDate) {}
}
