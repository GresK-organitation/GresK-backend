package com.gresk.modules.logistics.infrastructure.persistence.mapper;

import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.ItineraryId;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.infrastructure.persistence.entity.ItineraryEntity;
import com.gresk.modules.logistics.infrastructure.persistence.entity.ItinerarySegmentEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class ItineraryEntityMapper {

    public Itinerary toDomain(ItineraryEntity entity) {
        return Itinerary.reconstitute(new ItineraryId(entity.getId()), new TourId(entity.getTourId()), PromoterId.of(entity.getPromoterId()),
                entity.getSegments().stream().map(ItineraryEntityMapper::toDomain).toList(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public ItineraryEntity toEntity(Itinerary itinerary) {
        ItineraryEntity entity = ItineraryEntity.builder()
                .id(itinerary.getId().value()).tourId(itinerary.getTourId().value()).promoterId(itinerary.getPromoterId().value())
                .createdAt(itinerary.getCreatedAt()).updatedAt(itinerary.getUpdatedAt())
                .build();
        for (ItinerarySegment segment : itinerary.getSegments()) entity.getSegments().add(toEntity(segment, entity));
        return entity;
    }

    private static ItinerarySegment toDomain(ItinerarySegmentEntity segment) {
        return new ItinerarySegment(segment.getId(), segment.getType(), segment.getDepartureAt(), segment.getDepartureLocation(),
                segment.getArrivalAt(), segment.getArrivalLocation(), segment.getCarrierOrOperator(), segment.getSegmentCode(),
                segment.getConfirmationReference(), segment.getSeatOrCapacityInfo(), segment.getVoucherUrl(), segment.getNotes(),
                segment.getTravelerIds());
    }

    private static ItinerarySegmentEntity toEntity(ItinerarySegment segment, ItineraryEntity itinerary) {
        return ItinerarySegmentEntity.builder()
                .id(segment.id()).itinerary(itinerary).type(segment.type())
                .departureAt(segment.departureAt()).departureLocation(segment.departureLocation())
                .arrivalAt(segment.arrivalAt()).arrivalLocation(segment.arrivalLocation())
                .carrierOrOperator(segment.carrierOrOperator()).segmentCode(segment.segmentCode())
                .confirmationReference(segment.confirmationReference()).seatOrCapacityInfo(segment.seatOrCapacityInfo())
                .voucherUrl(segment.voucherUrl()).notes(segment.notes()).travelerIds(new HashSet<>(segment.travelerIds()))
                .build();
    }
}
