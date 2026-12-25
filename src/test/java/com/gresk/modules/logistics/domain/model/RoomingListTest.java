package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;
import com.gresk.modules.logistics.domain.exception.InvalidRoomingListException;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoomingListTest {

    private final RoomingList list = RoomingList.create(Trips.tour(UUID.randomUUID()), Trips.stay(),
            List.of(Trips.rooms(RoomType.DOUBLE, 1), Trips.rooms(RoomType.DOUBLE, 1), Trips.rooms(RoomType.SINGLE, 0)));
    private final UUID ana = UUID.randomUUID();
    private final UUID leo = UUID.randomUUID();

    @Test
    void reparto_sumaLosCuposDelMismoTipo() {
        list.assign(List.of(RoomAssignment.of(RoomType.DOUBLE, ana), RoomAssignment.of(RoomType.DOUBLE, leo)));
        assertThat(list.getAssignments()).hasSize(2);
        assertRejected(List.of(RoomAssignment.of(RoomType.DOUBLE, ana), RoomAssignment.of(RoomType.DOUBLE, leo),
                RoomAssignment.of(RoomType.DOUBLE, UUID.randomUUID())));
    }

    @Test
    void reparto_rechazaTiposSinContratar_excesos_yRepetidos() {
        assertRejected(List.of(RoomAssignment.of(RoomType.SINGLE, ana)));
        assertRejected(List.of(RoomAssignment.of(RoomType.TWIN, ana)));
        assertRejected(List.of(RoomAssignment.of(RoomType.DOUBLE, ana, leo, UUID.randomUUID())));
        assertRejected(List.of(RoomAssignment.of(RoomType.DOUBLE, ana), RoomAssignment.of(RoomType.DOUBLE, ana)));
        assertRejected(List.of(RoomAssignment.of(RoomType.DOUBLE, ana, ana)));
        UUID room = UUID.randomUUID();
        assertRejected(List.of(new RoomAssignment(room, RoomType.DOUBLE, List.of(ana), null), new RoomAssignment(room, RoomType.DOUBLE, List.of(leo), null)));
        assertThat(list.getAssignments()).isEmpty();
    }

    @Test
    void cambiar_soloVaciaElRepartoSiCambianLasHabitaciones() {
        list.assign(List.of(RoomAssignment.of(RoomType.DOUBLE, ana)));
        list.update(new HotelStay("Otro", null, Trips.START, Trips.END), List.of(Trips.rooms(RoomType.DOUBLE, 2)));
        assertThat(list.getAssignments()).hasSize(1);
        assertThat(list.getStay().hotelName()).isEqualTo("Otro");
        list.update(Trips.stay(), List.of(Trips.rooms(RoomType.DOUBLE, 3)));
        assertThat(list.getAssignments()).isEmpty();
    }

    @Test
    void estancia_cubreCadaNocheMenosLaDeSalida() {
        assertThat(Trips.stay().coversNightOf(Trips.START)).isTrue();
        assertThat(Trips.stay().coversNightOf(Trips.START.plusDays(2))).isTrue();
        assertThat(Trips.stay().coversNightOf(Trips.START.plusDays(3))).isFalse();
        assertThat(Trips.stay().coversNightOf(Trips.START.minusDays(1))).isFalse();
        assertThatThrownBy(() -> new HotelStay("H", null, Trips.START, Trips.START)).isInstanceOf(InvalidRoomingListException.class);
    }

    @Test
    void datosNoValidos_seExplican() {
        assertThatThrownBy(() -> Trips.rooms(RoomType.DOUBLE, -1)).isInstanceOf(InvalidLogisticsDataException.class);
        assertThatThrownBy(() -> new RoomAssignment(null, RoomType.DOUBLE, List.of(), null)).isInstanceOf(InvalidLogisticsDataException.class);
    }

    private void assertRejected(List<RoomAssignment> rooms) {
        assertThatThrownBy(() -> list.assign(rooms)).isInstanceOf(InvalidRoomingListException.class);
    }
}
