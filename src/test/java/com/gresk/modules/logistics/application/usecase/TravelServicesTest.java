package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.dto.RoomOccupancy;
import com.gresk.modules.logistics.domain.exception.CrewMemberNotFoundException;
import com.gresk.modules.logistics.domain.exception.ItineraryAlreadyExistsException;
import com.gresk.modules.logistics.domain.exception.ItineraryNotFoundException;
import com.gresk.modules.logistics.domain.exception.RoomingListNotFoundException;
import com.gresk.modules.logistics.domain.exception.TourNotFoundException;
import com.gresk.modules.logistics.domain.exception.TravelPartyAlreadyExistsException;
import com.gresk.modules.logistics.domain.exception.TravelPartyNotFoundException;
import com.gresk.modules.logistics.domain.model.Trips;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.domain.model.valueobject.IndividualNeed;
import com.gresk.modules.logistics.domain.model.valueobject.NeedType;
import com.gresk.modules.logistics.domain.model.valueobject.PersonRef;
import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.model.valueobject.TravelRole;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.valueobject.Name;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Grupo de viaje, itinerario, habitaciones y equipo. */
class TravelServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();

    private final InMemoryLogistics db = new InMemoryLogistics();
    private final UUID tour = db.tours.save(Trips.tour(PROMOTER)).getId().value();
    private final CreateTravelPartyService createParty = new CreateTravelPartyService(db.lookups, db.travelParties);
    private final CreateItineraryService createItinerary = new CreateItineraryService(db.lookups, db.itineraries);
    private final CreateRoomingListService createList = new CreateRoomingListService(db.lookups, db.roomingLists);

    @Test
    void grupo_unoPorGira_ySoloEnGirasPropias() {
        UUID party = createParty.execute(tour, PROMOTER).getId().value();
        assertThatThrownBy(() -> createParty.execute(tour, PROMOTER)).isInstanceOf(TravelPartyAlreadyExistsException.class);
        assertThatThrownBy(() -> createParty.execute(tour, OTHER)).isInstanceOf(TourNotFoundException.class);
        UpdateTravelPartyMembersService update = new UpdateTravelPartyMembersService(db.lookups, db.travelParties);
        update.execute(party, PROMOTER, List.of(Trips.member("Ana")));
        assertThatThrownBy(() -> update.execute(party, OTHER, List.of())).isInstanceOf(TravelPartyNotFoundException.class);
        GetTravelPartyByTourService get = new GetTravelPartyByTourService(db.lookups);
        assertThat(get.execute(tour, PROMOTER).getMembers()).hasSize(1);
        assertThatThrownBy(() -> get.execute(tour, OTHER)).isInstanceOf(TravelPartyNotFoundException.class);
    }

    @Test
    void necesidades_seBorranA30DiasDeAcabarLaGira() {
        UUID party = createParty.execute(tour, PROMOTER).getId().value();
        TravelPartyMember ana = new TravelPartyMember(null, new PersonRef(PersonType.CREW, UUID.randomUUID()), "Ana", TravelRole.OTHER,
                List.of(new IndividualNeed(NeedType.MEDICAL, "Insulina")), null, true);
        new UpdateTravelPartyMembersService(db.lookups, db.travelParties).execute(party, PROMOTER, List.of(ana));
        PurgeTravelNeedsService purge = new PurgeTravelNeedsService(db.travelParties);

        assertThat(purge.execute(Trips.END.plusDays(29))).isZero();
        assertThat(purge.execute(Trips.END.plusDays(30))).isEqualTo(1);
        assertThat(new GetTravelPartyByTourService(db.lookups).execute(tour, PROMOTER).getMembers()).singleElement()
                .satisfies(member -> assertThat(member.needs()).isEmpty());
        assertThat(purge.execute(Trips.END.plusDays(31))).isZero();
    }

    @Test
    void itinerario_unoPorGira_ySoloEnGirasPropias() {
        UUID itinerary = createItinerary.execute(tour, PROMOTER).getId().value();
        assertThatThrownBy(() -> createItinerary.execute(tour, PROMOTER)).isInstanceOf(ItineraryAlreadyExistsException.class);
        assertThatThrownBy(() -> createItinerary.execute(tour, OTHER)).isInstanceOf(TourNotFoundException.class);
        UpdateItinerarySegmentsService update = new UpdateItinerarySegmentsService(db.lookups, db.itineraries);
        update.execute(itinerary, PROMOTER, List.of(Trips.trip(Instant.parse("2027-03-02T08:00:00Z"), null)));
        assertThatThrownBy(() -> update.execute(itinerary, OTHER, List.of())).isInstanceOf(ItineraryNotFoundException.class);
        GetItineraryByTourService get = new GetItineraryByTourService(db.lookups);
        assertThat(get.execute(tour, PROMOTER).getSegments()).hasSize(1);
        assertThatThrownBy(() -> get.execute(tour, OTHER)).isInstanceOf(ItineraryNotFoundException.class);
    }

    @Test
    void habitaciones_seRepartenEntreQuienesViajan_ySeExportanConNombres() {
        UUID list = createList.execute(tour, PROMOTER, Trips.stay(), List.of(Trips.rooms(RoomType.DOUBLE, 1))).getId().value();
        GenerateRoomAssignmentsService generate = new GenerateRoomAssignmentsService(db.lookups, db.roomingLists);
        assertThatThrownBy(() -> generate.execute(list, PROMOTER)).isInstanceOf(TravelPartyNotFoundException.class);

        UUID party = createParty.execute(tour, PROMOTER).getId().value();
        TravelPartyMember ana = Trips.member("Ana");
        new UpdateTravelPartyMembersService(db.lookups, db.travelParties).execute(party, PROMOTER, List.of(ana, Trips.member("Leo")));
        assertThat(generate.execute(list, PROMOTER).getAssignments()).hasSize(1);
        ExportRoomingListService export = new ExportRoomingListService(db.lookups, db.travelParties);
        assertThat(export.execute(list, PROMOTER)).containsExactly(new RoomOccupancy(RoomType.DOUBLE, null, List.of("Ana", "Leo")));

        UUID gone = UUID.randomUUID();
        new UpdateRoomAssignmentsService(db.lookups, db.roomingLists).execute(list, PROMOTER,
                List.of(new RoomAssignment(null, RoomType.DOUBLE, List.of(ana.id(), gone), "101")));
        assertThat(export.execute(list, PROMOTER)).containsExactly(new RoomOccupancy(RoomType.DOUBLE, "101", List.of("Ana", gone.toString())));
        assertThatThrownBy(() -> export.execute(list, OTHER)).isInstanceOf(RoomingListNotFoundException.class);
    }

    @Test
    void estancias_seListanYCambianSoloLasPropias() {
        UUID list = createList.execute(tour, PROMOTER, Trips.stay(), List.of()).getId().value();
        assertThatThrownBy(() -> createList.execute(tour, OTHER, Trips.stay(), List.of())).isInstanceOf(TourNotFoundException.class);
        ListRoomingListsByTourService all = new ListRoomingListsByTourService(db.lookups, db.roomingLists);
        assertThat(all.execute(tour, PROMOTER, PageQuery.of(0, 20)).total()).isEqualTo(1);
        assertThatThrownBy(() -> all.execute(tour, OTHER, PageQuery.of(0, 20))).isInstanceOf(TourNotFoundException.class);
        new UpdateRoomingListService(db.lookups, db.roomingLists).execute(list, PROMOTER, Trips.stay(), List.of(Trips.rooms(RoomType.TWIN, 2)));
        assertThat(new GetRoomingListService(db.lookups).execute(list, PROMOTER).getAllotments()).hasSize(1);
    }

    @Test
    void equipo_altaCambioYBaja() {
        CrewProfile profile = new CrewProfile(Name.of("Marta"), "Sonido", null, null);
        UUID marta = new CreateCrewMemberService(db.crew).execute(PROMOTER, profile).getId().value();
        new UpdateCrewMemberService(db.lookups, db.crew).execute(marta, PROMOTER, profile,
                List.of(new IdentityDocument(IdentityDocumentType.PASSPORT, "A1", "España", null)));
        GetCrewMemberService get = new GetCrewMemberService(db.lookups);
        assertThat(get.execute(marta, PROMOTER).getDocuments()).hasSize(1);
        assertThatThrownBy(() -> get.execute(marta, OTHER)).isInstanceOf(CrewMemberNotFoundException.class);
        new DeactivateCrewMemberService(db.lookups, db.crew).execute(marta, PROMOTER);
        ListCrewMembersService list = new ListCrewMembersService(db.crew);
        assertThat(list.execute(PROMOTER, true, PageQuery.of(0, 20)).content()).isEmpty();
        assertThat(list.execute(PROMOTER, false, PageQuery.of(0, 20)).content()).hasSize(1);
    }
}
