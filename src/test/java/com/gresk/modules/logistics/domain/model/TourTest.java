package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;
import com.gresk.modules.logistics.domain.exception.InvalidTourException;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.PoiCategory;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TourTest {

    private final Tour tour = Trips.tour(UUID.randomUUID());

    @Test
    void crear_empiezaPlaneadaYOrdenaLasFechas() {
        Tour created = Trips.tour(UUID.randomUUID(), Trips.leg(UUID.randomUUID(), 2, Trips.END), Trips.leg(UUID.randomUUID(), 1, Trips.START));
        assertThat(created.getStatus()).isEqualTo(TourStatus.PLANNED);
        assertThat(created.getLegs()).extracting(TourLeg::sequenceOrder).containsExactly(1, 2);
        created.replaceLegs(List.of());
        assertThat(created.getLegs()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"PLANNED,ACTIVE,true", "PLANNED,CANCELLED,true", "PLANNED,COMPLETED,false", "PLANNED,PLANNED,false", "ACTIVE,COMPLETED,true",
            "ACTIVE,CANCELLED,true", "ACTIVE,PLANNED,false", "COMPLETED,ACTIVE,false", "CANCELLED,PLANNED,false"})
    void estados_soloAvanzan(TourStatus from, TourStatus to, boolean allowed) {
        assertThat(from.canBecome(to)).isEqualTo(allowed);
    }

    @Test
    void cancelar_anadeElMotivoALasNotas_yYaNoSeEdita() {
        tour.changeStatus(TourStatus.ACTIVE, "No se guarda");
        assertThat(tour.getDetails().notes()).isEqualTo("Nota");
        tour.changeStatus(TourStatus.CANCELLED, " Lluvia ");
        assertThat(tour.getDetails().notes()).isEqualTo("Nota | Lluvia");
        assertThatThrownBy(() -> tour.updateDetails(Trips.details())).isInstanceOf(InvalidTourException.class);
        assertThatThrownBy(() -> tour.changeStatus(TourStatus.ACTIVE, null)).isInstanceOf(InvalidTourException.class);
    }

    @Test
    void cancelar_sinMotivoOSinNotasPrevias() {
        assertThat(Trips.details().withNote(" ").notes()).isEqualTo("Nota");
        assertThat(new TourDetails("Gira", Trips.START, Trips.END, " ").withNote("Lluvia").notes()).isEqualTo("Lluvia");
    }

    @Test
    void datosNoValidos_seExplican() {
        assertThatThrownBy(() -> new TourDetails("Gira", Trips.END, Trips.START, null)).isInstanceOf(InvalidTourException.class);
        assertThatThrownBy(() -> new TourDetails(" ", Trips.START, Trips.END, null)).isInstanceOf(InvalidLogisticsDataException.class);
        assertThatThrownBy(() -> new TourDetails("Gira", null, Trips.END, null)).isInstanceOf(InvalidLogisticsDataException.class);
        assertThatThrownBy(() -> new EmergencyContact("Ana", null, null, null)).isInstanceOf(InvalidLogisticsDataException.class);
        assertThatThrownBy(() -> new PointOfInterest("Bar", null, null, null, null)).isInstanceOf(InvalidLogisticsDataException.class);
    }

    @Test
    void contactosYSitios_seSustituyen() {
        tour.replaceReferenceData(List.of(new EmergencyContact(" Ana ", " ", "600", null)),
                List.of(new PointOfInterest("Bar", PoiCategory.RESTAURANT, null, null, null)));
        assertThat(tour.getEmergencyContacts()).containsExactly(new EmergencyContact("Ana", null, "600", null));
        assertThat(tour.getPointsOfInterest()).hasSize(1);
    }
}
