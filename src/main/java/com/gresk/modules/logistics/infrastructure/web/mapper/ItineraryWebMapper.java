package com.gresk.modules.logistics.infrastructure.web.mapper;

import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.infrastructure.web.dto.ItineraryResponse;
import org.springframework.stereotype.Component;

@Component
public class ItineraryWebMapper {

    public ItineraryResponse toResponse(Itinerary itinerary) {
        return new ItineraryResponse(itinerary.getId().value(), itinerary.getTourId().value(),
                itinerary.getSegments().stream().map(ItineraryWebMapper::toResponse).toList(), itinerary.getUpdatedAt());
    }

    private static ItineraryResponse.Segment toResponse(ItinerarySegment segment) {
        return new ItineraryResponse.Segment(segment.id(), segment.type(), segment.departureAt(), segment.departureLocation(),
                segment.arrivalAt(), segment.arrivalLocation(), segment.carrierOrOperator(), segment.segmentCode(),
                segment.confirmationReference(), segment.seatOrCapacityInfo(), segment.voucherUrl(), segment.notes(), segment.travelerIds());
    }
}
