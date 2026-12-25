package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidRoomingListException;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Una estancia de hotel de una gira: las habitaciones contratadas y quién duerme en cada una. */
@Getter
public final class RoomingList {

    private final RoomingListId id;
    private final TourId tourId;
    private final PromoterId promoterId;
    private HotelStay stay;
    private List<RoomAllotment> allotments;
    private List<RoomAssignment> assignments;
    private final Instant createdAt;
    private Instant updatedAt;

    private RoomingList(RoomingListId id, TourId tourId, PromoterId promoterId, HotelStay stay, List<RoomAllotment> allotments,
                        List<RoomAssignment> assignments, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.tourId = tourId;
        this.promoterId = promoterId;
        this.stay = stay;
        this.allotments = List.copyOf(allotments);
        this.assignments = List.copyOf(assignments);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static RoomingList create(Tour tour, HotelStay stay, List<RoomAllotment> allotments) {
        Instant now = Instant.now();
        return new RoomingList(RoomingListId.generate(), tour.getId(), tour.getPromoterId(), stay, allotments, List.of(), now, now);
    }

    public static RoomingList reconstitute(RoomingListId id, TourId tourId, PromoterId promoterId, HotelStay stay,
                                           List<RoomAllotment> allotments, List<RoomAssignment> assignments, Instant createdAt,
                                           Instant updatedAt) {
        return new RoomingList(id, tourId, promoterId, stay, allotments, assignments, createdAt, updatedAt);
    }

    /** Si cambia cuántas habitaciones hay de algún tipo, el reparto se vacía: hay que volver a hacerlo. */
    public void update(HotelStay changedStay, List<RoomAllotment> changedAllotments) {
        Map<RoomType, Integer> before = roomsByType(allotments);
        stay = changedStay;
        allotments = List.copyOf(changedAllotments);
        if (!before.equals(roomsByType(allotments))) assignments = List.of();
        updatedAt = Instant.now();
    }

    /** Sustituye todo el reparto, hecho a mano o por {@code RoomingListGenerator}. */
    public void assign(List<RoomAssignment> changed) {
        requireRooms(changed);
        List<UUID> occupants = changed.stream().flatMap(room -> room.occupantIds().stream()).toList();
        if (occupants.stream().distinct().count() != occupants.size()) {
            throw new InvalidRoomingListException("Una persona no puede estar en más de una habitación");
        }
        if (changed.stream().map(RoomAssignment::id).distinct().count() != changed.size()) {
            throw new InvalidRoomingListException("Hay una habitación repetida");
        }
        assignments = List.copyOf(changed);
        updatedAt = Instant.now();
    }

    private void requireRooms(List<RoomAssignment> changed) {
        Map<RoomType, Integer> available = roomsByType(allotments);
        Map<RoomType, Integer> used = new EnumMap<>(RoomType.class);
        for (RoomAssignment room : changed) {
            if (room.occupantIds().size() > room.roomType().capacity()) {
                throw new InvalidRoomingListException("Hay más personas de las que caben en una habitación " + room.roomType());
            }
            used.merge(room.roomType(), 1, Integer::sum);
        }
        used.forEach((type, count) -> {
            int reserved = available.getOrDefault(type, 0);
            if (count > reserved) {
                throw new InvalidRoomingListException("El reparto usa " + count + " habitaciones " + type + " y solo hay " + reserved + " reservadas");
            }
        });
    }

    /** Las que hay de cada tipo, sin los que tienen cero. */
    public static Map<RoomType, Integer> roomsByType(List<RoomAllotment> allotments) {
        Map<RoomType, Integer> rooms = new EnumMap<>(RoomType.class);
        for (RoomAllotment allotment : allotments) {
            if (allotment.quantity() > 0) rooms.merge(allotment.roomType(), allotment.quantity(), Integer::sum);
        }
        return rooms;
    }
}
