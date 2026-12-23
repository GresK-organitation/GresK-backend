package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidItineraryException;
import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;
import com.gresk.modules.logistics.domain.exception.InvalidTravelPartyException;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomingPreference;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.valueobject.Name;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Grupo de viaje, itinerario y equipo. */
class TravelPlanTest {

    private final Tour tour = Trips.tour(UUID.randomUUID());

    @Test
    void grupo_nadieEstaDosVeces() {
        TravelParty party = TravelParty.create(tour);
        TravelPartyMember ana = Trips.member("Ana");
        TravelPartyMember twin = new TravelPartyMember(null, ana.person(), "Otra", ana.role(), null, null, true);
        TravelPartyMember sameId = new TravelPartyMember(ana.id(), Trips.member("X").person(), "Otra", ana.role(), null, null, true);
        assertThatThrownBy(() -> party.replaceMembers(List.of(ana, twin))).isInstanceOf(InvalidTravelPartyException.class);
        assertThatThrownBy(() -> party.replaceMembers(List.of(ana, sameId))).isInstanceOf(InvalidTravelPartyException.class);
        assertThat(party.getMembers()).isEmpty();
    }

    @Test
    void grupo_soloViajanLosActivos() {
        TravelParty party = TravelParty.create(tour);
        TravelPartyMember ana = Trips.member("Ana");
        TravelPartyMember out = new TravelPartyMember(null, Trips.member("Leo").person(), "Leo", ana.role(), null, null, false);
        party.replaceMembers(List.of(ana, out));
        assertThat(party.getActiveMembers()).containsExactly(ana);
        assertThat(out.roomingPreference()).isEqualTo(RoomingPreference.NONE);
    }

    @Test
    void itinerario_ordenaPorSalida_yRechazaRepetidos() {
        Itinerary itinerary = Itinerary.create(tour);
        ItinerarySegment late = Trips.trip(Instant.parse("2027-03-02T15:00:00Z"), null);
        ItinerarySegment early = Trips.trip(Instant.parse("2027-03-02T08:00:00Z"), null);
        itinerary.replaceSegments(List.of(late, early));
        assertThat(itinerary.getSegments()).containsExactly(early, late);
        assertThatThrownBy(() -> itinerary.replaceSegments(List.of(late, late))).isInstanceOf(InvalidItineraryException.class);
    }

    @Test
    void trayecto_cuentaElDiaEnMadrid() {
        // 23:30 UTC del día 1 ya es el día 2 en Madrid
        ItinerarySegment night = Trips.trip(Instant.parse("2027-03-01T23:30:00Z"), Instant.parse("2027-03-02T23:30:00Z"));
        assertThat(night.isOn(LocalDate.of(2027, 3, 1))).isFalse();
        assertThat(night.isOn(LocalDate.of(2027, 3, 2))).isTrue();
        assertThat(night.isOn(LocalDate.of(2027, 3, 3))).isTrue();
        assertThat(night.isOn(LocalDate.of(2027, 3, 4))).isFalse();
        assertThat(Trips.trip(Instant.parse("2027-03-02T08:00:00Z"), null).isOn(LocalDate.of(2027, 3, 3))).isFalse();
    }

    @Test
    void trayecto_noLlegaAntesDeSalir() {
        Instant departure = Instant.parse("2027-03-02T08:00:00Z");
        assertThatThrownBy(() -> Trips.trip(departure, departure.minusSeconds(1))).isInstanceOf(InvalidLogisticsDataException.class);
    }

    @Test
    void equipo_renuevaElDocumentoDeSuTipo_yConservaLosDemas() {
        CrewProfile profile = new CrewProfile(Name.of("Marta"), "Sonido", " ", null);
        CrewMember marta = CrewMember.create(PromoterId.of(UUID.randomUUID()), profile);
        IdentityDocument old = new IdentityDocument(IdentityDocumentType.PASSPORT, "A1", "España", null);
        IdentityDocument renewed = new IdentityDocument(IdentityDocumentType.PASSPORT, "A2", "España", null);
        IdentityDocument id = new IdentityDocument(IdentityDocumentType.NATIONAL_ID, "B1", "España", null);
        marta.update(profile, List.of(old, id));
        marta.update(profile, List.of(renewed));
        assertThat(marta.getDocuments()).containsExactlyInAnyOrder(renewed, id);
        assertThat(marta.getProfile().contactPhone()).isNull();
        marta.deactivate();
        assertThat(marta.isActive()).isFalse();
    }
}
