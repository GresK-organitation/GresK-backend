package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateRoomingListRequest(@NotNull UUID tourId, @NotBlank @Size(max = 255) String hotelName, @Size(max = 255) String hotelAddress,
                                       @NotNull LocalDate checkInDate, @NotNull LocalDate checkOutDate,
                                       @Size(max = 50) List<@NotNull @Valid RoomAllotmentRequest> allotments) {

    public HotelStay stay() {
        return new HotelStay(hotelName, hotelAddress, checkInDate, checkOutDate);
    }

    public List<RoomAllotment> toAllotments() {
        return allotments == null ? List.of() : allotments.stream().map(RoomAllotmentRequest::toAllotment).toList();
    }
}
