package com.gresk.modules.logistics.infrastructure.persistence.mapper;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.RoomingListId;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.infrastructure.persistence.entity.RoomAllotmentEmbeddable;
import com.gresk.modules.logistics.infrastructure.persistence.entity.RoomAssignmentEntity;
import com.gresk.modules.logistics.infrastructure.persistence.entity.RoomingListEntity;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class RoomingListEntityMapper {

    public RoomingList toDomain(RoomingListEntity entity) {
        return RoomingList.reconstitute(new RoomingListId(entity.getId()), new TourId(entity.getTourId()), PromoterId.of(entity.getPromoterId()),
                new HotelStay(entity.getHotelName(), entity.getHotelAddress(), entity.getCheckInDate(), entity.getCheckOutDate()),
                entity.getAllotments().stream().map(allotment -> new RoomAllotment(allotment.getRoomType(), allotment.getQuantity(),
                        new Money(allotment.getCostAmount(), allotment.getCostCurrency()))).toList(),
                entity.getAssignments().stream().map(room -> new RoomAssignment(room.getId(), room.getRoomType(), room.getOccupantIds(),
                        room.getRoomNumber())).toList(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public RoomingListEntity toEntity(RoomingList roomingList) {
        HotelStay stay = roomingList.getStay();
        RoomingListEntity entity = RoomingListEntity.builder()
                .id(roomingList.getId().value()).tourId(roomingList.getTourId().value()).promoterId(roomingList.getPromoterId().value())
                .hotelName(stay.hotelName()).hotelAddress(stay.hotelAddress()).checkInDate(stay.checkInDate()).checkOutDate(stay.checkOutDate())
                .createdAt(roomingList.getCreatedAt()).updatedAt(roomingList.getUpdatedAt())
                .build();
        for (RoomAllotment allotment : roomingList.getAllotments()) {
            entity.getAllotments().add(new RoomAllotmentEmbeddable(allotment.roomType(), allotment.quantity(), allotment.costPerNight().amount(),
                    allotment.costPerNight().currency(), entity.getAllotments().size()));
        }
        for (RoomAssignment room : roomingList.getAssignments()) {
            entity.getAssignments().add(RoomAssignmentEntity.builder()
                    .id(room.id()).roomingList(entity).position(entity.getAssignments().size()).roomType(room.roomType())
                    .roomNumber(room.roomNumber()).occupantIds(new ArrayList<>(room.occupantIds()))
                    .build());
        }
        return entity;
    }
}
