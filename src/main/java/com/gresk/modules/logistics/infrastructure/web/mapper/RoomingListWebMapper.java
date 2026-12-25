package com.gresk.modules.logistics.infrastructure.web.mapper;

import com.gresk.modules.logistics.application.dto.RoomOccupancy;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.infrastructure.web.dto.RoomingListResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoomingListWebMapper {

    public RoomingListResponse toResponse(RoomingList roomingList) {
        HotelStay stay = roomingList.getStay();
        return new RoomingListResponse(roomingList.getId().value(), roomingList.getTourId().value(), stay.hotelName(), stay.hotelAddress(),
                stay.checkInDate(), stay.checkOutDate(),
                roomingList.getAllotments().stream().map(allotment -> new RoomingListResponse.Allotment(allotment.roomType(),
                        allotment.quantity(), allotment.costPerNight().amount(), allotment.costPerNight().currency())).toList(),
                roomingList.getAssignments().stream().map(room -> new RoomingListResponse.Assignment(room.id(), room.roomType(),
                        room.occupantIds(), room.roomNumber())).toList(),
                roomingList.getUpdatedAt());
    }

    /** Una fila por habitación, en un formato que cualquier recepción puede abrir. */
    public String toCsv(List<RoomOccupancy> rooms) {
        StringBuilder csv = new StringBuilder("Room Type,Room Number,Occupant Count,Occupants\n");
        for (RoomOccupancy room : rooms) {
            csv.append(room.roomType()).append(',').append(cell(room.roomNumber())).append(',').append(room.occupantNames().size()).append(',')
                    .append(cell(String.join("; ", room.occupantNames()))).append('\n');
        }
        return csv.toString();
    }

    /** Entre comillas y, si empieza como una fórmula, con un apóstrofo delante para que la hoja de cálculo no la ejecute. */
    private static String cell(String value) {
        if (value == null) return "";
        String safe = value.matches("(?s)[=+\\-@\\t\\r].*") ? "'" + value : value;
        return '"' + safe.replace("\"", "\"\"") + '"';
    }
}
