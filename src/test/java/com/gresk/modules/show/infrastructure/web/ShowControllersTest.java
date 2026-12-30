package com.gresk.modules.show.infrastructure.web;

import com.gresk.modules.show.application.command.CancelShowCommand;
import com.gresk.modules.show.application.command.CreateShowCommand;
import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.application.command.PlaceHoldCommand;
import com.gresk.modules.show.application.command.SettleShowCommand;
import com.gresk.modules.show.application.port.in.AddLogEntryUseCase;
import com.gresk.modules.show.application.port.in.CancelShowUseCase;
import com.gresk.modules.show.application.port.in.ConfirmShowUseCase;
import com.gresk.modules.show.application.port.in.CreateShowUseCase;
import com.gresk.modules.show.application.port.in.DuplicateShowUseCase;
import com.gresk.modules.show.application.port.in.FinishShowUseCase;
import com.gresk.modules.show.application.port.in.GetShowTimelineUseCase;
import com.gresk.modules.show.application.port.in.GetShowUseCase;
import com.gresk.modules.show.application.port.in.ListShowsUseCase;
import com.gresk.modules.show.application.port.in.OpenSalesUseCase;
import com.gresk.modules.show.application.port.in.PlaceHoldUseCase;
import com.gresk.modules.show.application.port.in.RunViabilitySimulationUseCase;
import com.gresk.modules.show.application.port.in.SelectVenueUseCase;
import com.gresk.modules.show.application.port.in.SetListingDraftUseCase;
import com.gresk.modules.show.application.port.in.SettleShowUseCase;
import com.gresk.modules.show.application.port.in.StartExecutionUseCase;
import com.gresk.modules.show.application.port.in.UpdateShowDetailsUseCase;
import com.gresk.modules.show.application.query.ListShowsQuery;
import com.gresk.modules.show.domain.exception.ShowNotFoundException;
import com.gresk.modules.show.domain.exception.VenueHoldExpiredException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import com.gresk.modules.show.infrastructure.web.mapper.ShowWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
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

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({ShowController.class, ShowStatusController.class, ShowTimelineController.class, ShowWebMapper.class, SecurityContextService.class})
class ShowControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String SHOWS = "/api/v1/shows";
    private static final Show SHOW = Show.create(PromoterId.of(PROMOTER), "Gira", null);

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateShowUseCase create;
    @MockitoBean private DuplicateShowUseCase duplicate;
    @MockitoBean private UpdateShowDetailsUseCase update;
    @MockitoBean private SelectVenueUseCase selectVenue;
    @MockitoBean private SetListingDraftUseCase setListing;
    @MockitoBean private RunViabilitySimulationUseCase simulate;
    @MockitoBean private GetShowUseCase getShow;
    @MockitoBean private ListShowsUseCase list;
    @MockitoBean private PlaceHoldUseCase hold;
    @MockitoBean private ConfirmShowUseCase confirm;
    @MockitoBean private OpenSalesUseCase openSales;
    @MockitoBean private StartExecutionUseCase start;
    @MockitoBean private FinishShowUseCase finish;
    @MockitoBean private SettleShowUseCase settle;
    @MockitoBean private CancelShowUseCase cancel;
    @MockitoBean private GetShowTimelineUseCase timeline;
    @MockitoBean private AddLogEntryUseCase addEntry;

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(promoter(PROMOTER));
    }

    @Test
    void crearYDuplicar_devuelven201ConSuDireccion() throws Exception {
        when(create.execute(new CreateShowCommand(PROMOTER, "Gira", null))).thenReturn(SHOW);
        when(duplicate.execute(new DuplicateShowCommand(ID, PROMOTER, "Copia"))).thenReturn(SHOW);

        mvc.perform(send(post(SHOWS), "{\"name\":\"Gira\"}")).andExpect(status().isCreated())
                .andExpect(header().string("Location", SHOWS + "/" + SHOW.getId()))
                .andExpect(jsonPath("$.status").value("BORRADOR"))
                .andExpect(jsonPath("$.venueBooking").isEmpty());
        mvc.perform(send(post(SHOWS + "/" + ID + "/duplicate"), "{\"name\":\"Copia\"}")).andExpect(status().isCreated())
                .andExpect(header().string("Location", SHOWS + "/" + SHOW.getId()));
    }

    @Test
    void lista_vaPorPaginasDe100ComoMucho() throws Exception {
        when(list.execute(any())).thenAnswer(call -> new PageResult<>(List.of(SHOW), call.<ListShowsQuery>getArgument(0).page(), 41));

        mvc.perform(get(SHOWS).param("status", "EN_VENTA").param("size", "500").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Gira")).andExpect(jsonPath("$.total").value(41));
        verify(list).execute(new ListShowsQuery(PROMOTER, ShowStatus.EN_VENTA, new PageQuery(0, 100)));
        mvc.perform(get(SHOWS).param("status", "OTRO").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "POST | ''         | {\"name\":\" \"}",
            "PUT  | /x         | {\"name\":null}",
            "PUT  | /x/venue   | {\"venueId\":null,\"capacityConfigCode\":\"P\"}",
            "POST | /x/hold    | {\"holdDurationHours\":0}",
            "POST | /x/hold    | {\"holdDurationHours\":9000}",
            "POST | /x/simulate| {\"avgTicketPrice\":20,\"currency\":\"euros\",\"expectedSelloutPercent\":80}",
            "POST | /x/simulate| {\"avgTicketPrice\":20,\"currency\":\"EUR\",\"costLineItems\":[{\"label\":\"\",\"amount\":-1}]}",
            "POST | /x/settle  | {\"actualAttendance\":-1,\"actualRevenue\":1,\"actualCosts\":1}",
            "POST | /x/settle  | {\"actualAttendance\":1,\"actualRevenue\":10000000000,\"actualCosts\":1}",
            "POST | /x/timeline| {\"type\":\"NOTE\",\"actor\":\"\",\"description\":\"\"}"})
    void datosNoValidos_devuelven400(String method, String path, String body) throws Exception {
        mvc.perform(send(request(HttpMethod.valueOf(method.trim()), SHOWS + path.trim().replace("x", ID.toString())), body))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(create, update, selectVenue, hold, simulate, settle, addEntry);
    }

    @Test
    void cancelar_admiteNoMandarCuerpoYLimitaElMotivo() throws Exception {
        when(cancel.execute(any())).thenReturn(SHOW);

        mvc.perform(post(SHOWS + "/" + ID + "/cancel").with(promoter(PROMOTER))).andExpect(status().isOk());
        verify(cancel).execute(new CancelShowCommand(ID, PROMOTER, null));
        mvc.perform(send(post(SHOWS + "/" + ID + "/cancel"), "{\"reason\":\"" + "x".repeat(2001) + "\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void cambiosDeEstado_usanLaIdentidadDelToken() throws Exception {
        when(hold.execute(any())).thenReturn(SHOW);
        when(confirm.execute(ID, PROMOTER)).thenReturn(SHOW);
        when(openSales.execute(ID, PROMOTER)).thenReturn(SHOW);
        when(start.execute(ID, PROMOTER)).thenReturn(SHOW);
        when(finish.execute(ID, PROMOTER)).thenReturn(SHOW);
        when(settle.execute(any())).thenReturn(SHOW);

        mvc.perform(send(post(SHOWS + "/" + ID + "/hold"), "{\"holdDurationHours\":72}")).andExpect(status().isOk());
        for (String step : List.of("confirm", "open-sales", "start-execution", "finish")) {
            mvc.perform(post(SHOWS + "/" + ID + "/" + step).with(promoter(PROMOTER))).andExpect(status().isOk());
        }
        mvc.perform(send(post(SHOWS + "/" + ID + "/settle"), "{\"actualAttendance\":1,\"actualRevenue\":2,\"actualCosts\":1}"))
                .andExpect(status().isOk());
        verify(hold).execute(new PlaceHoldCommand(ID, PROMOTER, Duration.ofDays(3)));
        verify(settle).execute(new SettleShowCommand(ID, PROMOTER, 1, new BigDecimal("2"), BigDecimal.ONE));
    }

    @Test
    void fichaDeVenta_llegaComoFormulario() throws Exception {
        when(setListing.execute(any())).thenReturn(SHOW);
        String data = "{\"genres\":[\"INDIE\"],\"ticketPrice\":20,\"currency\":\"EUR\",\"totalCapacity\":10}";

        mvc.perform(multipart(HttpMethod.PUT, SHOWS + "/" + ID + "/listing").file(json("data", data)).file(image("coverImage"))
                .with(promoter(PROMOTER))).andExpect(status().isOk());
        verify(setListing).execute(argThat(command -> command.promoterId().equals(PROMOTER) && command.coverImage() != null));
        mvc.perform(multipart(HttpMethod.PUT, SHOWS + "/" + ID + "/listing").file(json("data", data.replace("20", "0")))
                .with(promoter(PROMOTER))).andExpect(status().isBadRequest());
    }

    @Test
    void bitacora_seLeePorPaginasYSeAmplia() throws Exception {
        ShowLogEntry entry = ShowLogEntry.record(SHOW.getId(), LogEntryType.NOTE, "Marta", "Nota", null, List.of(AssetId.of("doc")));
        when(addEntry.execute(any())).thenReturn(entry);
        when(timeline.execute(ID, PROMOTER, new PageQuery(1, 5))).thenReturn(new PageResult<>(List.of(entry), new PageQuery(1, 5), 6));
        String url = SHOWS + "/" + ID + "/timeline";

        mvc.perform(send(post(url), "{\"type\":\"NOTE\",\"actor\":\"Marta\",\"description\":\"Nota\"}")).andExpect(status().isCreated())
                .andExpect(header().string("Location", url)).andExpect(jsonPath("$.attachments[0]").value("doc"));
        mvc.perform(get(url).param("page", "1").param("size", "5").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].actor").value("Marta")).andExpect(jsonPath("$.total").value(6));
    }

    @Test
    void soloParaPromotoras_yLosErroresLlevanSuCodigo() throws Exception {
        when(getShow.execute(ID, PROMOTER)).thenThrow(new ShowNotFoundException(ID));
        when(confirm.execute(ID, PROMOTER)).thenThrow(new VenueHoldExpiredException(new ShowId(ID)));

        mvc.perform(get(SHOWS + "/" + ID).with(promoter(PROMOTER))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SHOW_NOT_FOUND"));
        mvc.perform(post(SHOWS + "/" + ID + "/confirm").with(promoter(PROMOTER))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VENUE_HOLD_EXPIRED"));
        mvc.perform(get(SHOWS).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(post(SHOWS + "/" + ID + "/confirm").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(SHOWS + "/" + ID + "/timeline").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(SHOWS)).andExpect(status().isUnauthorized());
    }
}
