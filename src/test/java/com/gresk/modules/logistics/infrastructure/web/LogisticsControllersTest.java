package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.dto.RoomOccupancy;
import com.gresk.modules.logistics.application.port.in.ChangeTourStatusUseCase;
import com.gresk.modules.logistics.application.port.in.CreateCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.CreateItineraryUseCase;
import com.gresk.modules.logistics.application.port.in.CreateRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.CreateTourUseCase;
import com.gresk.modules.logistics.application.port.in.CreateTravelPartyUseCase;
import com.gresk.modules.logistics.application.port.in.DeactivateCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.ExportRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.GenerateRoomAssignmentsUseCase;
import com.gresk.modules.logistics.application.port.in.GenerateTourBookPdfUseCase;
import com.gresk.modules.logistics.application.port.in.GenerateTourBookUseCase;
import com.gresk.modules.logistics.application.port.in.GetCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.GetItineraryByTourUseCase;
import com.gresk.modules.logistics.application.port.in.GetRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.GetTourUseCase;
import com.gresk.modules.logistics.application.port.in.GetTravelPartyByTourUseCase;
import com.gresk.modules.logistics.application.port.in.ListCrewMembersUseCase;
import com.gresk.modules.logistics.application.port.in.ListRoomingListsByTourUseCase;
import com.gresk.modules.logistics.application.port.in.ListToursUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateCrewMemberUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateItinerarySegmentsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateRoomAssignmentsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateRoomingListUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTourDetailsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTourLegsUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTourReferenceDataUseCase;
import com.gresk.modules.logistics.application.port.in.UpdateTravelPartyMembersUseCase;
import com.gresk.modules.logistics.domain.exception.TourNotFoundException;
import com.gresk.modules.logistics.domain.exception.TravelPartyAlreadyExistsException;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.Trips;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.infrastructure.web.mapper.CrewMemberWebMapper;
import com.gresk.modules.logistics.infrastructure.web.mapper.ItineraryWebMapper;
import com.gresk.modules.logistics.infrastructure.web.mapper.RoomingListWebMapper;
import com.gresk.modules.logistics.infrastructure.web.mapper.TourWebMapper;
import com.gresk.modules.logistics.infrastructure.web.mapper.TravelPartyWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Name;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({TourController.class, TourBookController.class, TravelPartyController.class, ItineraryController.class, RoomingListController.class,
        CrewMemberController.class, TourWebMapper.class, TravelPartyWebMapper.class, ItineraryWebMapper.class, RoomingListWebMapper.class,
        CrewMemberWebMapper.class, SecurityContextService.class})
class LogisticsControllersTest {

    private static final String BASE = "/api/v1/logistics";
    private static final UUID PROMOTER = UUID.randomUUID();
    private static final String ID = "00000000-0000-0000-0000-000000000001";

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateTourUseCase createTour;
    @MockitoBean private GetTourUseCase getTour;
    @MockitoBean private ListToursUseCase listTours;
    @MockitoBean private UpdateTourDetailsUseCase updateDetails;
    @MockitoBean private UpdateTourLegsUseCase updateLegs;
    @MockitoBean private UpdateTourReferenceDataUseCase updateReferenceData;
    @MockitoBean private ChangeTourStatusUseCase changeStatus;
    @MockitoBean private GenerateTourBookUseCase tourBook;
    @MockitoBean private GenerateTourBookPdfUseCase tourBookPdf;
    @MockitoBean private CreateTravelPartyUseCase createParty;
    @MockitoBean private GetTravelPartyByTourUseCase getParty;
    @MockitoBean private UpdateTravelPartyMembersUseCase updateMembers;
    @MockitoBean private CreateItineraryUseCase createItinerary;
    @MockitoBean private GetItineraryByTourUseCase getItinerary;
    @MockitoBean private UpdateItinerarySegmentsUseCase updateSegments;
    @MockitoBean private CreateRoomingListUseCase createList;
    @MockitoBean private GetRoomingListUseCase getList;
    @MockitoBean private ListRoomingListsByTourUseCase lists;
    @MockitoBean private UpdateRoomingListUseCase updateList;
    @MockitoBean private GenerateRoomAssignmentsUseCase generateRooms;
    @MockitoBean private UpdateRoomAssignmentsUseCase updateRooms;
    @MockitoBean private ExportRoomingListUseCase export;
    @MockitoBean private CreateCrewMemberUseCase createCrew;
    @MockitoBean private GetCrewMemberUseCase getCrew;
    @MockitoBean private ListCrewMembersUseCase listCrew;
    @MockitoBean private UpdateCrewMemberUseCase updateCrew;
    @MockitoBean private DeactivateCrewMemberUseCase deactivateCrew;

    private final Tour tour = Trips.tour(PROMOTER, Trips.leg(UUID.randomUUID(), 1, Trips.START));
    private final CrewMember marta = CrewMember.create(PromoterId.of(PROMOTER), new CrewProfile(Name.of("Marta"), "Sonido", null, null));

    @Test
    void crear_devuelve201ConSuDireccion() throws Exception {
        when(createTour.execute(any(), any(), any(), any())).thenReturn(tour);
        when(createParty.execute(any(), any())).thenReturn(TravelParty.create(tour));
        when(createItinerary.execute(any(), any())).thenReturn(Itinerary.create(tour));
        RoomingList list = RoomingList.create(tour, Trips.stay(), List.of(Trips.rooms(RoomType.TWIN, 2)));
        when(createList.execute(any(), any(), any(), any())).thenReturn(list);
        when(createCrew.execute(any(), any())).thenReturn(marta);
        String ofTour = "{\"tourId\":\"" + ID + "\"}";
        created("/tours", "{\"artistId\":\"" + ID + "\",\"name\":\"Gira\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-10\"}", "/tours/" + tour.getId().value())
                .andExpect(jsonPath("$.status").value("PLANNED")).andExpect(jsonPath("$.legs[0].venueName").value("Sala escrita"));
        created("/travel-parties", ofTour, "/travel-parties/by-tour/" + tour.getId().value());
        created("/itineraries", ofTour, "/itineraries/by-tour/" + tour.getId().value());
        created("/rooming-lists", "{\"tourId\":\"" + ID + "\",\"hotelName\":\"H\",\"checkInDate\":\"2027-03-01\",\"checkOutDate\":\"2027-03-02\"}",
                "/rooming-lists/" + list.getId().value()).andExpect(jsonPath("$.allotments[0].costAmount").value(80.50));
        created("/crew-members", "{\"name\":\"Marta\",\"defaultRole\":\"Sonido\"}", "/crew-members/" + marta.getId().value());
        verify(createTour).execute(PROMOTER, UUID.fromString(ID), new TourDetails("Gira", Trips.START, Trips.END, null), List.of());
    }

    @Test
    void lasListas_vanPorPaginasDe100ComoMucho() throws Exception {
        when(listTours.execute(any(), any(), any())).thenAnswer(call -> new PageResult<>(List.of(tour), call.getArgument(2), 7));
        when(listCrew.execute(any(), anyBoolean(), any())).thenAnswer(call -> new PageResult<>(List.of(marta), call.getArgument(2), 7));
        when(lists.execute(any(), any(), any())).thenAnswer(call -> new PageResult<>(List.of(RoomingList.create(tour, Trips.stay(), List.of())),
                call.getArgument(2), 7));
        for (String path : List.of("/tours", "/crew-members", "/rooming-lists/by-tour/" + ID)) {
            mvc.perform(mine(get(BASE + path + "?size=500"))).andExpect(status().isOk()).andExpect(jsonPath("$.size").value(100))
                    .andExpect(jsonPath("$.total").value(7)).andExpect(jsonPath("$.content[0].id").exists());
        }
        mvc.perform(mine(get(BASE + "/tours?status=ACTIVE"))).andExpect(status().isOk());
        verify(listTours).execute(PROMOTER, TourStatus.ACTIVE, PageQuery.of(0, 20));
        mvc.perform(mine(get(BASE + "/tours?status=OTRO"))).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "POST | /tours | {\"name\":\"Gira\"}",
            "PUT | /tours/{id} | {\"name\":\" \",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-02\"}",
            "PUT | /tours/{id}/legs | {\"legs\":[{\"sequenceOrder\":1}]}",
            "PUT | /tours/{id}/legs | {\"legs\":[null]}",
            "PUT | /tours/{id}/reference-data | {\"emergencyContacts\":[{\"name\":\"Ana\"}]}",
            "PUT | /tours/{id}/reference-data | {\"pointsOfInterest\":[{\"name\":\"Bar\",\"category\":\"OTHER\",\"latitude\":91,\"longitude\":0}]}",
            "PATCH | /tours/{id}/status | {\"targetStatus\":\"OTRO\"}",
            "PATCH | /tours/{id}/status | {}",
            "POST | /travel-parties | {}",
            "PUT | /travel-parties/{id}/members | {\"members\":[{\"displayName\":\"Ana\"}]}",
            "POST | /itineraries | {}",
            "PUT | /itineraries/{id}/segments | {\"segments\":[{\"type\":\"BARCO\"}]}",
            "PUT | /itineraries/{id}/segments | {\"segments\":[{\"type\":\"TRAIN\"}]}",
            "POST | /rooming-lists | {\"hotelName\":\"H\"}",
            "PUT | /rooming-lists/{id} | {\"hotelName\":\"H\",\"checkInDate\":\"2027-03-01\",\"checkOutDate\":\"2027-03-02\",\"allotments\":[{\"roomType\":\"TWIN\",\"quantity\":1,\"costAmount\":-1,\"currency\":\"EUR\"}]}",
            "PUT | /rooming-lists/{id}/assignments | {\"assignments\":[{\"roomType\":\"TWIN\",\"occupantIds\":[]}]}",
            "POST | /crew-members | {\"name\":\"Marta\"}",
            "PUT | /crew-members/{id} | {\"name\":\"Marta\",\"defaultRole\":\"X\",\"documents\":[{\"type\":\"PASSPORT\"}]}"})
    void datosNoValidos_devuelven400(String method, String path, String body) throws Exception {
        mvc.perform(send(request(HttpMethod.valueOf(method), BASE + path.replace("{id}", ID)), body)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").exists());
        verifyNoInteractions(createTour, updateDetails, updateLegs, updateReferenceData, changeStatus, createParty, updateMembers, createItinerary,
                updateSegments, createList, updateList, updateRooms, createCrew, updateCrew);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/tours", "/tours/" + ID, "/tours/" + ID + "/tour-book", "/travel-parties/by-tour/" + ID, "/itineraries/by-tour/" + ID,
            "/rooming-lists/" + ID, "/crew-members"})
    void soloParaPromotoras(String path) throws Exception {
        mvc.perform(get(BASE + path)).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE + path).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
    }

    @Test
    void loQueNoExisteOEsDeOtra_es404_yLoRepetido409() throws Exception {
        when(getTour.execute(any(), any())).thenThrow(new TourNotFoundException(tour.getId().value()));
        when(createParty.execute(any(), any())).thenThrow(new TravelPartyAlreadyExistsException(tour.getId().value()));
        mvc.perform(mine(get(BASE + "/tours/" + ID))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("TOUR_NOT_FOUND"));
        mvc.perform(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + ID + "\"}")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TRAVEL_PARTY_ALREADY_EXISTS"));
        mvc.perform(mine(get(BASE + "/tours/no-es-un-id"))).andExpect(status().isBadRequest());
    }

    @Test
    void grupoYTrayectos_lleganEnteros() throws Exception {
        TravelPartyMember ana = Trips.member("Ana");
        TravelParty party = TravelParty.create(tour);
        party.replaceMembers(List.of(ana));
        Itinerary itinerary = Itinerary.create(tour);
        itinerary.replaceSegments(List.of(Trips.trip(Instant.parse("2027-03-02T08:00:00Z"), null, ana.id())));
        when(updateMembers.execute(any(), any(), any())).thenReturn(party);
        when(updateSegments.execute(any(), any(), any())).thenReturn(itinerary);
        mvc.perform(send(put(BASE + "/travel-parties/" + ID + "/members"), """
                {"members":[{"personType":"CREW","personId":"%s","displayName":"Ana","role":"DRIVER",
                  "roomingPreference":{"preferredRoomType":"TWIN","doNotShareWith":["%s"]}}]}""".formatted(ID, ID))).andExpect(status().isOk())
                .andExpect(jsonPath("$.members[0].displayName").value("Ana")).andExpect(jsonPath("$.members[0].roomingPreference.doNotShareWith").isEmpty());
        verify(updateMembers).execute(eq(UUID.fromString(ID)), eq(PROMOTER), argThat(members -> members.getFirst().active()
                && members.getFirst().roomingPreference().preferredRoomType() == RoomType.TWIN));
        mvc.perform(send(put(BASE + "/itineraries/" + ID + "/segments"),
                "{\"segments\":[{\"type\":\"TRAIN\",\"departureAt\":\"2027-03-02T15:00:00Z\",\"departureLocation\":\"A\",\"arrivalLocation\":\"B\"}]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.segments[0].travelerIds[0]").value(ana.id().toString()));
    }

    @Test
    void libroYReparto_seDescargan() throws Exception {
        when(tourBook.execute(any(), any())).thenReturn(new TourBook(tour, List.of(), List.of()));
        when(tourBookPdf.execute(any(), any())).thenReturn(new byte[] {1});
        when(export.execute(any(), any())).thenReturn(List.of(new RoomOccupancy(RoomType.SINGLE, "1", List.of("Íñigo"))));
        mvc.perform(mine(get(BASE + "/tours/" + ID + "/tour-book"))).andExpect(status().isOk()).andExpect(jsonPath("$.tourName").value("Gira"));
        mvc.perform(mine(get(BASE + "/tours/" + ID + "/tour-book/pdf"))).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"tour-book-" + ID + ".pdf\""));
        mvc.perform(mine(get(BASE + "/rooming-lists/" + ID + "/export.csv"))).andExpect(status().isOk())
                .andExpect(content().contentType("text/csv;charset=UTF-8")).andExpect(content().string(containsString("Íñigo")));
    }

    private ResultActions created(String path, String body, String location) throws Exception {
        return mvc.perform(send(post(BASE + path), body)).andExpect(status().isCreated()).andExpect(header().string("Location", BASE + location));
    }

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
