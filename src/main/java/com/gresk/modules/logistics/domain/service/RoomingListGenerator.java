package com.gresk.modules.logistics.domain.service;

import com.gresk.modules.logistics.domain.exception.InsufficientRoomAllotmentException;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reparte las habitaciones contratadas: primero quienes quieren dormir juntos, luego quienes prefieren individual y, al final, el resto
 * de dos en dos sin juntar a quien no quiere. Va por orden y no busca el mejor reparto posible: si no llega, falla en lugar de dejar a
 * alguien sin cama.
 */
public final class RoomingListGenerator {

    private final Map<RoomType, Integer> available;
    private final List<TravelPartyMember> pending;
    private final List<RoomAssignment> rooms = new ArrayList<>();

    private RoomingListGenerator(List<TravelPartyMember> members, List<RoomAllotment> allotments) {
        this.available = RoomingList.roomsByType(allotments);
        this.pending = new ArrayList<>(members);
    }

    /** @throws InsufficientRoomAllotmentException si con esas habitaciones no caben todos */
    public static List<RoomAssignment> generate(List<TravelPartyMember> members, List<RoomAllotment> allotments) {
        RoomingListGenerator generator = new RoomingListGenerator(members, allotments);
        generator.placeMutualPairs(members);
        generator.placeWhoPrefersSingle(members);
        generator.placeTheRest();
        return List.copyOf(generator.rooms);
    }

    private void placeMutualPairs(List<TravelPartyMember> members) {
        for (TravelPartyMember member : members) {
            if (!pending.contains(member)) continue;
            pending.stream().filter(other -> member.prefers(other) && other.prefers(member) && member.accepts(other)).findFirst().ifPresent(other -> {
                RoomType wanted = member.roomingPreference().preferredRoomType();
                boolean fits = wanted != null && wanted.capacity() > 1;
                place(List.of(fits ? wanted : RoomType.TWIN, RoomType.DOUBLE, RoomType.TWIN), member, other);
            });
        }
    }

    private void placeWhoPrefersSingle(List<TravelPartyMember> members) {
        for (TravelPartyMember member : members) {
            if (!pending.contains(member) || member.roomingPreference().preferredRoomType() != RoomType.SINGLE) continue;
            if (available.getOrDefault(RoomType.SINGLE, 0) > 0) place(List.of(RoomType.SINGLE), member);
        }
    }

    private void placeTheRest() {
        while (!pending.isEmpty()) {
            TravelPartyMember first = pending.getFirst();
            pending.stream().skip(1).filter(first::accepts).findFirst().ifPresentOrElse(
                    other -> place(List.of(RoomType.DOUBLE, RoomType.TWIN), first, other),
                    () -> place(List.of(RoomType.SINGLE), first));
        }
    }

    /** En una habitación del primer tipo que quede. */
    private void place(List<RoomType> types, TravelPartyMember... occupants) {
        RoomType type = types.stream().filter(candidate -> available.getOrDefault(candidate, 0) > 0).findFirst()
                .orElseThrow(() -> new InsufficientRoomAllotmentException(types.stream().distinct().toList()));
        available.merge(type, -1, Integer::sum);
        rooms.add(RoomAssignment.of(type, Arrays.stream(occupants).map(TravelPartyMember::id).toArray(UUID[]::new)));
        pending.removeAll(List.of(occupants));
    }
}
