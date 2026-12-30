package com.gresk.modules.logistics.domain.service;

import com.gresk.modules.logistics.domain.exception.InsufficientRoomAllotmentException;
import com.gresk.modules.logistics.domain.model.Trips;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomingPreference;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

class RoomingListGeneratorTest {

    private final TravelPartyMember ana = Trips.member("Ana");
    private final TravelPartyMember leo = Trips.member("Leo");
    private final TravelPartyMember eva = Trips.member("Eva");

    @Test
    void quienesSeEligen_duermenJuntosEnLoQuePrefieren() {
        List<RoomAssignment> rooms = RoomingListGenerator.generate(List.of(wants(ana, RoomType.DOUBLE, leo), eva, wants(leo, null, ana)),
                List.of(Trips.rooms(RoomType.TWIN, 1), Trips.rooms(RoomType.DOUBLE, 1), Trips.rooms(RoomType.SINGLE, 1)));
        assertThat(rooms).extracting(RoomAssignment::roomType, RoomAssignment::occupantIds)
                .containsExactly(tuple(RoomType.DOUBLE, List.of(ana.id(), leo.id())), tuple(RoomType.SINGLE, List.of(eva.id())));
    }

    @Test
    void sinPreferenciaDeHabitacion_laParejaVaATwin_oALoQueQuede() {
        List<TravelPartyMember> pair = List.of(wants(ana, RoomType.SINGLE, leo), wants(leo, null, ana));
        assertThat(RoomingListGenerator.generate(pair, List.of(Trips.rooms(RoomType.TWIN, 1), Trips.rooms(RoomType.DOUBLE, 1))))
                .extracting(RoomAssignment::roomType).containsExactly(RoomType.TWIN);
        assertThat(RoomingListGenerator.generate(pair, List.of(Trips.rooms(RoomType.DOUBLE, 1))))
                .extracting(RoomAssignment::roomType).containsExactly(RoomType.DOUBLE);
    }

    @Test
    void siSoloUnoElige_noCuenta() {
        assertThat(RoomingListGenerator.generate(List.of(wants(ana, null, eva), leo, eva),
                List.of(Trips.rooms(RoomType.DOUBLE, 1), Trips.rooms(RoomType.SINGLE, 1))).getFirst().occupantIds())
                .containsExactly(ana.id(), leo.id());
    }

    @Test
    void noJuntaAQuienNoQuiere_enNingunSentido() {
        TravelPartyMember picky = Trips.with(leo, new RoomingPreference(null, ana.id(), Set.of(ana.id())));
        List<RoomAllotment> rooms = List.of(Trips.rooms(RoomType.DOUBLE, 1), Trips.rooms(RoomType.SINGLE, 1));
        assertThat(RoomingListGenerator.generate(List.of(wants(ana, null, leo), picky, eva), rooms))
                .extracting(RoomAssignment::occupantIds).containsExactly(List.of(ana.id(), eva.id()), List.of(leo.id()));
    }

    @Test
    void quienPrefiereIndividual_laTieneMientrasQueden() {
        RoomingPreference single = new RoomingPreference(RoomType.SINGLE, null, null);
        List<RoomAssignment> rooms = RoomingListGenerator.generate(List.of(Trips.with(ana, single), Trips.with(leo, single), eva),
                List.of(Trips.rooms(RoomType.SINGLE, 1), Trips.rooms(RoomType.TWIN, 1)));
        assertThat(rooms).extracting(RoomAssignment::roomType).containsExactly(RoomType.SINGLE, RoomType.TWIN);
    }

    @Test
    void siNoCabenTodos_falla_ySinNadieNoReparteNada() {
        List<TravelPartyMember> three = List.of(ana, leo, eva);
        List<RoomAllotment> one = List.of(Trips.rooms(RoomType.DOUBLE, 1));
        assertThatThrownBy(() -> RoomingListGenerator.generate(three, one)).isInstanceOf(InsufficientRoomAllotmentException.class);
        assertThat(RoomingListGenerator.generate(List.of(), one)).isEmpty();
    }

    private static TravelPartyMember wants(TravelPartyMember member, RoomType type, TravelPartyMember roommate) {
        return Trips.with(member, new RoomingPreference(type, roommate.id(), Set.of()));
    }
}
