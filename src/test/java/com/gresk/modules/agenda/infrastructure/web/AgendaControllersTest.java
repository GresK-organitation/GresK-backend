package com.gresk.modules.agenda.infrastructure.web;

import com.gresk.modules.agenda.application.command.CompleteCalendarConnectionCommand;
import com.gresk.modules.agenda.application.command.DeleteAgendaEntryCommand;
import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.application.command.UpdateAgendaEntryCommand;
import com.gresk.modules.agenda.application.dto.AgendaItem;
import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.application.dto.SyncResult;
import com.gresk.modules.agenda.application.port.in.CompleteCalendarConnectionUseCase;
import com.gresk.modules.agenda.application.port.in.CompleteTaskUseCase;
import com.gresk.modules.agenda.application.port.in.CreateAgendaEntryUseCase;
import com.gresk.modules.agenda.application.port.in.DeleteAgendaEntryUseCase;
import com.gresk.modules.agenda.application.port.in.DisconnectCalendarUseCase;
import com.gresk.modules.agenda.application.port.in.GetAgendaEntryUseCase;
import com.gresk.modules.agenda.application.port.in.GetAgendaViewUseCase;
import com.gresk.modules.agenda.application.port.in.GetCalendarAuthorizationUrlUseCase;
import com.gresk.modules.agenda.application.port.in.HandleCalendarWebhookUseCase;
import com.gresk.modules.agenda.application.port.in.ListCalendarAccountsUseCase;
import com.gresk.modules.agenda.application.port.in.SyncCalendarUseCase;
import com.gresk.modules.agenda.application.port.in.UpdateAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.exception.InvalidOAuthStateException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.EntityReference;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.LinkedEntityType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceFrequency;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import com.gresk.modules.agenda.domain.model.valueobject.UpdateScope;
import com.gresk.modules.agenda.infrastructure.web.mapper.AgendaWebMapper;
import com.gresk.modules.agenda.infrastructure.web.mapper.CalendarSyncWebMapper;
import com.gresk.modules.event.api.EventView;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({AgendaController.class, CalendarSyncController.class, CalendarWebhookController.class, AgendaWebMapper.class,
        CalendarSyncWebMapper.class, SecurityContextService.class})
class AgendaControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String ENTRIES = "/api/v1/agenda/entries";
    private static final String SYNC = "/api/v1/agenda/calendar-sync";
    private static final Instant START = Instant.parse("2030-01-07T09:00:00Z");

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateAgendaEntryUseCase createEntry;
    @MockitoBean private GetAgendaEntryUseCase getEntry;
    @MockitoBean private UpdateAgendaEntryUseCase updateEntry;
    @MockitoBean private DeleteAgendaEntryUseCase deleteEntry;
    @MockitoBean private CompleteTaskUseCase completeTask;
    @MockitoBean private GetAgendaViewUseCase getView;
    @MockitoBean private GetCalendarAuthorizationUrlUseCase authorizationUrl;
    @MockitoBean private CompleteCalendarConnectionUseCase completeConnection;
    @MockitoBean private ListCalendarAccountsUseCase listAccounts;
    @MockitoBean private SyncCalendarUseCase syncCalendar;
    @MockitoBean private DisconnectCalendarUseCase disconnect;
    @MockitoBean private HandleCalendarWebhookUseCase webhook;

    private static AgendaEntry series() {
        return AgendaEntry.create(PromoterId.of(PROMOTER), EntryType.TASK, new EntryDetails("Llamar", null, START, null, false, "#FF3B00", null,
                        new EntityReference(LinkedEntityType.EVENT, ID), 30),
                new RecurrenceRule(RecurrenceFrequency.WEEKLY, 1, null, null, Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), null));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(promoter(PROMOTER));
    }

    @Test
    void create_devuelve201ConSuDireccion() throws Exception {
        AgendaEntry created = series();
        when(createEntry.execute(any())).thenReturn(created);
        mvc.perform(send(post(ENTRIES), """
                        {"type":"TASK","title":"Llamar","startAt":"2030-01-07T09:00:00Z","recurrenceFrequency":"WEEKLY",
                         "recurrenceByDay":["FRIDAY","MONDAY"],"linkedEntityType":"EVENT","linkedEntityId":"%s"}""".formatted(ID)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", ENTRIES + "/" + created.getId()))
                .andExpect(jsonPath("$.recurrenceByDay").value("FRIDAY,MONDAY"))
                .andExpect(jsonPath("$.startAt").value("2030-01-07T09:00:00Z"))
                .andExpect(jsonPath("$.linkedEntityId").value(ID.toString()));
        verify(createEntry).execute(argThat(command -> command.promoterId().equals(PROMOTER) && command.recurrence().interval() == 1
                && command.recurrence().byDay().size() == 2));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\":\"Sin tipo\"}",
            "{\"type\":\"TASK\",\"title\":\" \"}",
            "{\"type\":\"FIESTA\",\"title\":\"A\"}",
            "{\"type\":\"TASK\",\"title\":\"A\",\"color\":\"rojo\"}",
            "{\"type\":\"TASK\",\"title\":\"A\",\"recurrenceFrequency\":\"DAILY\",\"recurrenceInterval\":0}",
            "{\"type\":\"TASK\",\"title\":\"A\",\"recurrenceFrequency\":\"MONTHLY\",\"recurrenceByMonthDay\":32}",
            "{\"type\":\"TASK\",\"title\":\"A\",\"reminderMinutesBefore\":-1}"})
    void create_conDatosNoValidos_da400(String body) throws Exception {
        mvc.perform(send(post(ENTRIES), body)).andExpect(status().isBadRequest());
        verifyNoInteractions(createEntry);
    }

    @Test
    void entrada_leerCambiarCompletarYBorrar() throws Exception {
        AgendaEntry entry = series();
        when(getEntry.execute(ID, PROMOTER)).thenReturn(entry);
        when(updateEntry.execute(any())).thenReturn(entry);
        when(completeTask.execute(ID, PROMOTER)).thenReturn(entry);
        mvc.perform(get(ENTRIES + "/" + ID).with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Llamar"));
        mvc.perform(send(put(ENTRIES + "/" + ID).param("scope", "THIS_ONLY").param("occurrenceDate", START.toString()), "{\"title\":\"Otra\"}"))
                .andExpect(status().isOk());
        verify(updateEntry).execute(new UpdateAgendaEntryCommand(ID, PROMOTER, UpdateScope.THIS_ONLY, START, EntryDetails.of("Otra", null, null, false)));
        mvc.perform(patch(ENTRIES + "/" + ID + "/complete").with(promoter(PROMOTER))).andExpect(status().isOk());
        mvc.perform(delete(ENTRIES + "/" + ID).with(promoter(PROMOTER))).andExpect(status().isNoContent());
        verify(deleteEntry).execute(new DeleteAgendaEntryCommand(ID, PROMOTER, UpdateScope.ALL, null));
        mvc.perform(delete(ENTRIES + "/" + ID).param("scope", "THIS_ONLY").with(promoter(PROMOTER))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("OCCURRENCE_DATE_REQUIRED"));
    }

    @Test
    void view_pintaEntradasYConciertos() throws Exception {
        AgendaEntry entry = series();
        EventView concert = new EventView(ID, PROMOTER, "Bolo", null, EventView.Status.PUBLISHED, START, Set.of(), null, "EUR", new BigDecimal("10.00"), 100, 40,
                new EventView.Venue(null, "Sala", "Girona"), null, List.of(), null);
        when(getView.execute(any())).thenReturn(List.of(AgendaItem.Entry.occurrence(entry, START), AgendaItem.Entry.single(entry), new AgendaItem.Concert(concert)));
        mvc.perform(get("/api/v1/agenda/view").param("from", "2030-01-01").param("to", "2030-01-31").param("types", "TASK,GRESK_EVENT")
                        .with(promoter(PROMOTER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].source").value("AGENDA"))
                .andExpect(jsonPath("$.items[0].seriesId").value(entry.getId().toString()))
                .andExpect(jsonPath("$.items[2].type").value("GRESK_EVENT"))
                .andExpect(jsonPath("$.items[2].soldPercentage").value(40));
        verify(getView).execute(argThat(query -> query.types().equals(Set.of(AgendaItemType.TASK, AgendaItemType.GRESK_EVENT))));
    }

    @ParameterizedTest
    @CsvSource({"2030-01-31, 2030-01-01, TASK", "2030-01-01, 2033-01-01, TASK", "2030-01-01, 2030-01-02, FIESTA", "ayer, 2030-01-02, TASK"})
    void view_conRangoOTiposNoValidos_da400(String from, String to, String types) throws Exception {
        mvc.perform(get("/api/v1/agenda/view").param("from", from).param("to", to).param("types", types).with(promoter(PROMOTER)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("La vuelta del proveedor siempre acaba en la página de integraciones")
    void callback_llevaALaWeb() throws Exception {
        String page = "http://localhost:3000/promoter/integrations?provider=google&";
        mvc.perform(get(SYNC + "/google/callback").param("code", "c").param("state", "s"))
                .andExpect(status().isFound()).andExpect(header().string("Location", page + "connected=true"));
        verify(completeConnection).execute(new CompleteCalendarConnectionCommand(CalendarProvider.GOOGLE, "s", "c"));
        mvc.perform(get(SYNC + "/google/callback").param("error", "access_denied").param("state", "s"))
                .andExpect(status().isFound()).andExpect(header().string("Location", page + "error=CALENDAR_ACCESS_DENIED"));
        when(completeConnection.execute(any())).thenThrow(new InvalidOAuthStateException());
        mvc.perform(get(SYNC + "/google/callback").param("code", "c").param("state", "s"))
                .andExpect(status().isFound()).andExpect(header().string("Location", page + "error=INVALID_OAUTH_STATE"));
    }

    @Test
    void cuentas_enCastellanoYSinElErrorDelProveedor() throws Exception {
        CalendarSyncAccount failed = CalendarSyncAccount.reconstitute().id(CalendarSyncAccountId.generate()).provider(CalendarProvider.OUTLOOK)
                .status(SyncStatus.ERROR).lastError("PROVIDER_FAILED").createdAt(START).build();
        CalendarSyncAccount old = CalendarSyncAccount.reconstitute().id(CalendarSyncAccountId.generate()).provider(CalendarProvider.GOOGLE)
                .status(SyncStatus.ERROR).lastError("{\"access_token\":\"secreto\"}").createdAt(START).build();
        when(listAccounts.execute(PROMOTER)).thenReturn(List.of(failed, old));
        mvc.perform(get(SYNC).with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].provider").value("OUTLOOK"))
                .andExpect(jsonPath("$[0].lastError").value("El calendario no ha respondido. Lo volvemos a intentar solos cada 15 minutos."))
                .andExpect(jsonPath("$[1].lastError").value("La última sincronización ha fallado. Lo volvemos a intentar solos cada 15 minutos."));
    }

    @Test
    void sincronizarYDesconectar() throws Exception {
        when(authorizationUrl.execute(PROMOTER, CalendarProvider.OUTLOOK)).thenReturn("https://login.example");
        mvc.perform(get(SYNC + "/outlook/authorize").with(promoter(PROMOTER))).andExpect(jsonPath("$.authorizationUrl").value("https://login.example"));
        mvc.perform(get(SYNC + "/yahoo/authorize").with(promoter(PROMOTER))).andExpect(status().isUnprocessableEntity());
        when(syncCalendar.execute(ID, PROMOTER)).thenReturn(new SyncResult(1, 2, START))
                .thenThrow(new CalendarProviderFailedException(CalendarProvider.GOOGLE, "500"));
        mvc.perform(post(SYNC + "/" + ID + "/sync-now").with(promoter(PROMOTER))).andExpect(status().isOk()).andExpect(jsonPath("$.pulledCount").value(2));
        mvc.perform(post(SYNC + "/" + ID + "/sync-now").with(promoter(PROMOTER))).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("CALENDAR_PROVIDER_FAILED"));
        mvc.perform(delete(SYNC + "/" + ID).with(promoter(PROMOTER))).andExpect(status().isNoContent());
        verify(disconnect).execute(ID, PROMOTER);
    }

    @Test
    void webhooks_dejanPasarLosAvisosValidos() throws Exception {
        String google = SYNC + "/webhook/google";
        String outlook = SYNC + "/webhook/outlook";
        mvc.perform(post(google).header("X-Goog-Channel-ID", "c").header("X-Goog-Resource-State", "sync")).andExpect(status().isOk());
        verifyNoInteractions(webhook);
        mvc.perform(post(google).header("X-Goog-Channel-ID", "c").header("X-Goog-Channel-Token", "t")).andExpect(status().isOk());
        verify(webhook).execute(new HandleCalendarWebhookCommand(CalendarProvider.GOOGLE, "c", "t"));

        mvc.perform(post(outlook).param("validationToken", "eco")).andExpect(status().isOk()).andExpect(content().string("eco"));
        mvc.perform(post(outlook).contentType(MediaType.APPLICATION_JSON).content("no es json")).andExpect(status().isAccepted());
        var wrong = new HandleCalendarWebhookCommand(CalendarProvider.OUTLOOK, "b", "mal");
        doThrow(new InvalidWebhookCredentialsException()).when(webhook).execute(wrong);
        String bad = "{\"subscriptionId\":\"b\",\"clientState\":\"mal\"}";
        mvc.perform(post(outlook).contentType(MediaType.APPLICATION_JSON).content("{\"value\":[" + bad + "]}")).andExpect(status().isUnauthorized());
        mvc.perform(post(outlook).contentType(MediaType.APPLICATION_JSON)
                .content("{\"value\":[" + bad + ",{\"subscriptionId\":\"a\",\"clientState\":\"bien\"}]}")).andExpect(status().isAccepted());
    }

    @Test
    void soloParaPromotoras() throws Exception {
        mvc.perform(get(ENTRIES + "/" + ID).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(SYNC).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        mvc.perform(get(ENTRIES + "/" + ID)).andExpect(status().isUnauthorized());
        verifyNoInteractions(getEntry, listAccounts);
    }
}
