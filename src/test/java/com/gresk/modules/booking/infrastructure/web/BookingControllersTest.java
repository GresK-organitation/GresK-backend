package com.gresk.modules.booking.infrastructure.web;

import com.gresk.modules.booking.application.command.CancelBookingCommand;
import com.gresk.modules.booking.application.command.CompleteMilestoneCommand;
import com.gresk.modules.booking.application.command.PromoteHoldCommand;
import com.gresk.modules.booking.application.command.RescheduleBookingCommand;
import com.gresk.modules.booking.application.command.SkipMilestoneCommand;
import com.gresk.modules.booking.application.command.UpdateDaySheetCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.dto.VenueSchedule;
import com.gresk.modules.booking.application.port.in.CancelBookingUseCase;
import com.gresk.modules.booking.application.port.in.CheckExclusivityUseCase;
import com.gresk.modules.booking.application.port.in.CompleteMilestoneUseCase;
import com.gresk.modules.booking.application.port.in.CreateHoldUseCase;
import com.gresk.modules.booking.application.port.in.GetArtistTimelineUseCase;
import com.gresk.modules.booking.application.port.in.GetBookingUseCase;
import com.gresk.modules.booking.application.port.in.GetVenueGanttUseCase;
import com.gresk.modules.booking.application.port.in.ListBookingsUseCase;
import com.gresk.modules.booking.application.port.in.PromoteHoldUseCase;
import com.gresk.modules.booking.application.port.in.RescheduleBookingUseCase;
import com.gresk.modules.booking.application.port.in.SkipMilestoneUseCase;
import com.gresk.modules.booking.application.port.in.UpdateDaySheetUseCase;
import com.gresk.modules.booking.application.query.ListBookingsQuery;
import com.gresk.modules.booking.domain.exception.BookingNotFoundException;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetEntry;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetItemType;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneBlueprint;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneType;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.Territory;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.modules.booking.infrastructure.web.mapper.BookingWebMapper;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({BookingController.class, BookingPlanningController.class, BookingCalendarController.class, BookingWebMapper.class,
        SecurityContextService.class})
class BookingControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String BOOKINGS = "/api/v1/bookings";
    private static final Instant DATE = Instant.parse("2031-05-10T20:00:00Z");
    private static final Territory GIRONA = new Territory("España", null, "Girona", null);
    private static final String VENUE_JSON = "{\"venueName\":\"Sala X\",\"country\":\"España\",\"city\":\"Girona\"}";

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateHoldUseCase create;
    @MockitoBean private GetBookingUseCase getBooking;
    @MockitoBean private ListBookingsUseCase list;
    @MockitoBean private PromoteHoldUseCase promote;
    @MockitoBean private RescheduleBookingUseCase reschedule;
    @MockitoBean private CancelBookingUseCase cancel;
    @MockitoBean private CompleteMilestoneUseCase complete;
    @MockitoBean private SkipMilestoneUseCase skip;
    @MockitoBean private UpdateDaySheetUseCase updateDaySheet;
    @MockitoBean private CheckExclusivityUseCase checkExclusivity;
    @MockitoBean private GetVenueGanttUseCase gantt;
    @MockitoBean private GetArtistTimelineUseCase timeline;

    private final Booking booking = Booking.create(PromoterId.of(PROMOTER), ARTIST, new VenueRef(null, "Sala X", GIRONA), DATE,
            BookingStatus.HOLD_1, Instant.now().plusSeconds(3600), List.of(new MilestoneBlueprint(MilestoneType.PAYMENT, "Pago", -30),
                    new MilestoneBlueprint(MilestoneType.LICENSE, "Licencia", -60)), new TerritorialExclusivity(GIRONA, 15, 10), "Nota");
    private final BookingDetails details = new BookingDetails(booking, "Rosalía");

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(promoter(PROMOTER));
    }

    @Test
    void reservar_devuelve201ConSuDireccionYElNombreDelArtista() throws Exception {
        when(create.execute(any())).thenReturn(details);
        mvc.perform(send(post(BOOKINGS + "/holds"), """
                        {"artistId":"%s","venue":%s,"eventDate":"%s","holdLevel":"HOLD_1","holdExpiresAt":"%s",
                         "milestoneBlueprints":[{"type":"PAYMENT","title":"Pago","offsetDays":-30}],
                         "exclusivity":{"country":"España","city":"Girona","daysBefore":15,"daysAfter":10}}""".formatted(ARTIST, VENUE_JSON, DATE, DATE)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", BOOKINGS + "/" + booking.getId()))
                .andExpect(jsonPath("$.artistName").value("Rosalía"))
                .andExpect(jsonPath("$.venueCity").value("Girona"))
                .andExpect(jsonPath("$.exclusivityDaysAfter").value(10))
                .andExpect(jsonPath("$.milestones[0].status").value("PENDING"));
        verify(create).execute(argThat(command -> command.promoterId().equals(PROMOTER) && command.milestones().size() == 1
                && command.exclusivity().daysBefore() == 15 && !command.forceIgnoreConflicts()));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "POST  | /holds                | {\"holdLevel\":\"HOLD_1\"}",
            "POST  | /holds                | {\"holdLevel\":\"OTRO\"}",
            "POST  | /exclusivity/check    | {\"venue\":{\"venueName\":\"\"}}",
            "PATCH | /x/promote            | {}",
            "PATCH | /x/reschedule         | {\"reason\":\"sin fecha\"}",
            "PUT   | /x/day-sheet          | {\"entries\":[]}",
            "PUT   | /x/day-sheet          | {\"showDate\":\"2031-05-10\",\"entries\":[{\"time\":\"25:00\",\"type\":\"DOORS\",\"label\":\"a\"}]}",
            "PUT   | /x/day-sheet          | {\"showDate\":\"2031-05-10\",\"entries\":[{\"time\":\"20:00\",\"type\":\"DOORS\",\"label\":\"\"}]}"})
    void datosNoValidos_devuelven400(String method, String path, String body) throws Exception {
        mvc.perform(send(request(HttpMethod.valueOf(method.trim()), BOOKINGS + path.trim().replace("/x/", "/" + ID + "/")), body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(create, checkExclusivity, promote, reschedule, updateDaySheet);
    }

    @Test
    void lista_vaPorPaginasDe100ComoMucho() throws Exception {
        when(list.execute(any())).thenAnswer(call -> new PageResult<>(List.of(details), call.<ListBookingsQuery>getArgument(0).page(), 7));
        var range = get(BOOKINGS).param("from", "2031-01-01T00:00:00Z").param("to", "2032-01-01T00:00:00Z").with(promoter(PROMOTER));
        mvc.perform(range.param("status", "HOLD_1").param("size", "500")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(booking.getId().toString())).andExpect(jsonPath("$.total").value(7))
                .andExpect(jsonPath("$.size").value(100));
        mvc.perform(get(BOOKINGS).param("from", "2032-01-01T00:00:00Z").param("to", "2031-01-01T00:00:00Z").with(promoter(PROMOTER)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_BOOKING_DATA"));
        mvc.perform(get(BOOKINGS).with(promoter(PROMOTER))).andExpect(status().isBadRequest());
    }

    @Test
    void cambios_admitenNoMandarCuerpoDondeEsOpcional() throws Exception {
        UUID milestone = UUID.randomUUID();
        when(cancel.execute(any())).thenReturn(details);
        when(complete.execute(any())).thenReturn(details);
        when(skip.execute(any())).thenReturn(details);
        when(promote.execute(any())).thenReturn(details);
        when(reschedule.execute(any())).thenReturn(details);
        String url = BOOKINGS + "/" + ID;

        mvc.perform(post(url + "/cancel").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(send(post(url + "/cancel"), "{\"reason\":\"Lluvia\"}")).andExpect(status().isOk());
        mvc.perform(patch(url + "/milestones/" + milestone + "/complete").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(send(patch(url + "/milestones/" + milestone + "/skip"), "{\"reason\":\"No\"}")).andExpect(status().isOk());
        mvc.perform(send(patch(url + "/promote"), "{\"targetStatus\":\"CONFIRMED\"}")).andExpect(status().isOk());
        mvc.perform(send(patch(url + "/reschedule"), "{\"newEventDate\":\"2031-05-10T20:00:00Z\"}")).andExpect(status().isOk());

        verify(cancel).execute(new CancelBookingCommand(ID, PROMOTER, null));
        verify(cancel).execute(new CancelBookingCommand(ID, PROMOTER, "Lluvia"));
        verify(complete).execute(new CompleteMilestoneCommand(ID, milestone, PROMOTER, null));
        verify(skip).execute(new SkipMilestoneCommand(ID, milestone, PROMOTER, "No"));
        verify(promote).execute(new PromoteHoldCommand(ID, PROMOTER, BookingStatus.CONFIRMED, null));
        verify(reschedule).execute(new RescheduleBookingCommand(ID, PROMOTER, DATE, null));
    }

    @Test
    void hojaDeRuta_404SiNoLaTieneYHorasSinSegundos() throws Exception {
        when(getBooking.execute(ID, PROMOTER)).thenReturn(details);
        when(updateDaySheet.execute(any())).thenReturn(details);
        String url = BOOKINGS + "/" + ID + "/day-sheet";
        mvc.perform(get(url).with(promoter(PROMOTER))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("DAY_SHEET_NOT_FOUND"));

        DaySheet sheet = new DaySheet(LocalDate.of(2031, 5, 10), List.of(new DaySheetEntry(LocalTime.of(20, 0), DaySheetItemType.DOORS, "Puertas", null)));
        booking.assignDaySheet(sheet);
        mvc.perform(get(url).with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.showDate").value("2031-05-10"))
                .andExpect(jsonPath("$.entries[0].time").value("20:00"));
        mvc.perform(send(put(url), "{\"showDate\":\"2031-05-10\",\"entries\":[{\"time\":\"20:00\",\"type\":\"DOORS\",\"label\":\"Puertas\"}]}"))
                .andExpect(status().isOk());
        verify(updateDaySheet).execute(new UpdateDaySheetCommand(ID, PROMOTER, sheet));
    }

    @Test
    void calendarios_yExclusividad() throws Exception {
        when(gantt.execute(any())).thenReturn(List.of(new VenueSchedule(null, "Sala X", List.of(details))));
        when(timeline.execute(any())).thenReturn(List.of(booking));
        when(checkExclusivity.execute(any())).thenReturn(List.of(booking));

        mvc.perform(get(BOOKINGS + "/venues/gantt").param("from", DATE.toString()).param("to", DATE.toString()).with(promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].bars[0].artistName").value("Rosalía"))
                .andExpect(jsonPath("$[0].bars[0].end").value("2031-05-11T00:00:00Z"));
        mvc.perform(get(BOOKINGS + "/artists/" + ARTIST + "/timeline").param("from", DATE.toString()).param("to", DATE.toString())
                        .with(promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].pendingMilestones").value(2))
                .andExpect(jsonPath("$[0].nextMilestoneTitle").value("Licencia"));
        mvc.perform(send(post(BOOKINGS + "/exclusivity/check"),
                        "{\"artistId\":\"%s\",\"venue\":%s,\"eventDate\":\"%s\",\"daysBefore\":1,\"daysAfter\":2}".formatted(ARTIST, VENUE_JSON, DATE)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].conflictingBookingId").value(booking.getId().toString()));
        verify(checkExclusivity).execute(argThat(query -> query.exclusivity().equals(new TerritorialExclusivity(GIRONA, 1, 2))));
    }

    @Test
    void soloParaPromotoras_yLosErroresLlevanSuCodigo() throws Exception {
        when(getBooking.execute(ID, PROMOTER)).thenThrow(new BookingNotFoundException(ID));
        mvc.perform(get(BOOKINGS + "/" + ID).with(promoter(PROMOTER))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("BOOKING_NOT_FOUND"));
        mvc.perform(get(BOOKINGS + "/" + ID).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(BOOKINGS + "/" + ID + "/day-sheet").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(BOOKINGS + "/venues/gantt").param("from", DATE.toString()).param("to", DATE.toString())
                .with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(BOOKINGS)).andExpect(status().isUnauthorized());
    }
}
