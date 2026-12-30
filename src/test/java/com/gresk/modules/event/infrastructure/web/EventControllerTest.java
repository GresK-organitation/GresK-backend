package com.gresk.modules.event.infrastructure.web;

import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.application.command.CreateEventCommand;
import com.gresk.modules.event.application.command.SetDiscountCommand;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.ChangeTicketVatRateUseCase;
import com.gresk.modules.event.application.port.in.CreateEventUseCase;
import com.gresk.modules.event.application.port.in.GetCalendarEventsUseCase;
import com.gresk.modules.event.application.port.in.GetEventUseCase;
import com.gresk.modules.event.application.port.in.GetHeatmapUseCase;
import com.gresk.modules.event.application.port.in.GetLastMinuteEventsUseCase;
import com.gresk.modules.event.application.port.in.ListEventsUseCase;
import com.gresk.modules.event.application.port.in.PublishEventUseCase;
import com.gresk.modules.event.application.port.in.RemoveDiscountUseCase;
import com.gresk.modules.event.application.port.in.SetDiscountUseCase;
import com.gresk.modules.event.application.port.in.UpdateEventUseCase;
import com.gresk.modules.event.application.query.CalendarEventsQuery;
import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.application.query.HeatmapQuery;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.HeatmapDay;
import com.gresk.modules.event.infrastructure.web.mapper.CalendarWebMapper;
import com.gresk.modules.event.infrastructure.web.mapper.EventWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({EventController.class, EventWebMapper.class, CalendarWebMapper.class, SecurityContextService.class})
class EventControllerTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final String EVENTS = "/api/v1/events";
    private static final Event EVENT = Event.create("Mourn", PromoterId.of(PROMOTER));
    private static final String ID = EVENT.getId().value().toString();
    private static final EventDetails DETAILS = new EventDetails(EVENT, List.of(new ArtistView(UUID.randomUUID(), "Cabeza", null)));
    private static final String BODY = """
            {"title": "Mourn", "genres": ["INDIE"], "price": 18, "currency": "EUR", "totalCapacity": 100,
             "eventDate": "2027-03-12T20:30:00Z", "venueId": "%s", "flashDealEnabled": true, "flashDealHoursThreshold": 24,
             "flashDealDiscountPercent": 20}""".formatted(UUID.randomUUID());

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateEventUseCase createEvent;
    @MockitoBean private UpdateEventUseCase updateEvent;
    @MockitoBean private PublishEventUseCase publishEvent;
    @MockitoBean private GetEventUseCase getEvent;
    @MockitoBean private ListEventsUseCase listEvents;
    @MockitoBean private GetLastMinuteEventsUseCase getLastMinuteEvents;
    @MockitoBean private SetDiscountUseCase setDiscount;
    @MockitoBean private RemoveDiscountUseCase removeDiscount;
    @MockitoBean private ChangeTicketVatRateUseCase changeTicketVatRate;
    @MockitoBean private GetCalendarEventsUseCase getCalendarEvents;
    @MockitoBean private GetHeatmapUseCase getHeatmap;
    @MockitoBean private ImageUrlResolverPort images;

    @Test
    void crear_devuelve201ConSuDireccionYLaIdentidadDelToken() throws Exception {
        when(createEvent.execute(any())).thenReturn(DETAILS);

        mvc.perform(multipart(EVENTS).file(json("data", BODY)).file(image("coverImage")).with(promoter(PROMOTER)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", EVENTS + "/" + ID))
                .andExpect(jsonPath("$.artists[0].name").value("Cabeza"));

        ArgumentCaptor<CreateEventCommand> command = ArgumentCaptor.forClass(CreateEventCommand.class);
        verify(createEvent).execute(command.capture());
        assertThat(command.getValue().promoterId()).isEqualTo(PROMOTER);
        assertThat(command.getValue().discount().percent()).isEqualTo(20);
        assertThat(command.getValue().sheet().coverImage()).isNotNull();
    }

    @Test
    void crear_validaYExigeSerPromotora() throws Exception {
        mvc.perform(multipart(EVENTS).file(json("data", "{\"title\": \" \"}")).with(promoter(PROMOTER))).andExpect(status().isBadRequest());
        mvc.perform(multipart(EVENTS).file(json("data", BODY)).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
    }

    @Test
    void editarPublicarYRebajar() throws Exception {
        when(updateEvent.execute(any())).thenReturn(DETAILS);
        when(publishEvent.execute(EVENT.getId().value(), PROMOTER)).thenReturn(DETAILS);
        when(setDiscount.execute(new SetDiscountCommand(EVENT.getId().value(), PROMOTER, new BigDecimal("12.5"), null, 24)))
                .thenReturn(DETAILS);
        when(removeDiscount.execute(EVENT.getId().value(), PROMOTER)).thenReturn(DETAILS);

        mvc.perform(multipart(HttpMethod.PUT, EVENTS + "/" + ID).file(json("data", "{\"title\": \"Otro\"}")).with(promoter(PROMOTER)))
                .andExpect(status().isOk());
        mvc.perform(put(EVENTS + "/" + ID + "/publish").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(put(EVENTS + "/" + ID + "/discount").contentType(MediaType.APPLICATION_JSON)
                .content("{\"price\": 12.5, \"durationHours\": 24}").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(delete(EVENTS + "/" + ID + "/discount").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(put(EVENTS + "/" + ID + "/publish").with(fan(PROMOTER))).andExpect(status().isForbidden());
    }

    @Test
    void ivaDeLaEntrada_entre0Y100() throws Exception {
        when(changeTicketVatRate.execute(EVENT.getId().value(), PROMOTER, new BigDecimal("21"))).thenReturn(DETAILS);

        mvc.perform(put(EVENTS + "/" + ID + "/ticket-vat").contentType(MediaType.APPLICATION_JSON).content("{\"rate\": 21}")
                .with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.ticketVatRate").value(10));
        mvc.perform(put(EVENTS + "/" + ID + "/ticket-vat").contentType(MediaType.APPLICATION_JSON).content("{\"rate\": 101}")
                .with(promoter(PROMOTER))).andExpect(status().isBadRequest());
        mvc.perform(put(EVENTS + "/" + ID + "/ticket-vat").contentType(MediaType.APPLICATION_JSON).content("{\"rate\": 21}")
                .with(fan(PROMOTER))).andExpect(status().isForbidden());
    }

    @Test
    void ficha_esPublica() throws Exception {
        when(getEvent.execute(new GetEventQuery(EVENT.getId().value(), null))).thenReturn(DETAILS);
        when(getEvent.execute(new GetEventQuery(EVENT.getId().value(), PROMOTER)))
                .thenThrow(new EventNotFoundException(EVENT.getId().value()));

        mvc.perform(get(EVENTS + "/" + ID)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Mourn"));
        mvc.perform(get(EVENTS + "/" + ID).with(promoter(PROMOTER))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EVENT_NOT_FOUND"));
        mvc.perform(get(EVENTS + "/no-es-un-id")).andExpect(status().isBadRequest());
    }

    @Test
    void listas_vanPorPaginas() throws Exception {
        PageResult<EventDetails> page = new PageResult<>(List.of(DETAILS), PageQuery.of(0, 1), 7);
        when(listEvents.execute(any())).thenReturn(page);
        when(getLastMinuteEvents.execute(PageQuery.of(0, 1))).thenReturn(page);

        mvc.perform(get(EVENTS).param("q", "mourn").param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(7));
        mvc.perform(get(EVENTS + "/last-minute").param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(ID));
        mvc.perform(get(EVENTS).param("dateFrom", "ayer")).andExpect(status().isBadRequest());
    }

    @Test
    void calendario() throws Exception {
        when(getCalendarEvents.execute(new CalendarEventsQuery(PROMOTER, Instant.parse("2027-03-01T00:00:00Z"),
                Instant.parse("2027-04-01T00:00:00Z")))).thenReturn(List.of(EVENT));
        when(getHeatmap.execute(new HeatmapQuery(PROMOTER, YearMonth.of(2027, 3))))
                .thenReturn(List.of(new HeatmapDay(LocalDate.of(2027, 3, 1), 2, 40)));

        mvc.perform(get(EVENTS + "/calendar").param("from", "2027-03-01").param("to", "2027-03-31").with(promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalCount").value(1));
        mvc.perform(get(EVENTS + "/calendar/heatmap").param("year", "2027").param("month", "3").with(promoter(PROMOTER)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.days[0].avgOccupationPercentage").value(40));
        mvc.perform(get(EVENTS + "/calendar/heatmap").param("year", "2027").param("month", "13").with(promoter(PROMOTER)))
                .andExpect(status().isBadRequest());
    }
}
