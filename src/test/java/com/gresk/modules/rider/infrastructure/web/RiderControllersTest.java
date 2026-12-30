package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.application.command.CreateRiderCommand;
import com.gresk.modules.rider.application.dto.ChecklistReview;
import com.gresk.modules.rider.application.dto.PendingRider;
import com.gresk.modules.rider.application.dto.RiderPdf;
import com.gresk.modules.rider.application.port.in.AddLineItemUseCase;
import com.gresk.modules.rider.application.port.in.ArchiveRiderUseCase;
import com.gresk.modules.rider.application.port.in.CloneRiderUseCase;
import com.gresk.modules.rider.application.port.in.CreateRiderUseCase;
import com.gresk.modules.rider.application.port.in.DecideSubstitutionUseCase;
import com.gresk.modules.rider.application.port.in.GenerateRiderPdfUseCase;
import com.gresk.modules.rider.application.port.in.GetEventChecklistUseCase;
import com.gresk.modules.rider.application.port.in.GetPendingRidersUseCase;
import com.gresk.modules.rider.application.port.in.GetPublicRiderUseCase;
import com.gresk.modules.rider.application.port.in.GetRiderAlertsUseCase;
import com.gresk.modules.rider.application.port.in.GetRiderUseCase;
import com.gresk.modules.rider.application.port.in.LinkRiderToEventUseCase;
import com.gresk.modules.rider.application.port.in.ListRidersUseCase;
import com.gresk.modules.rider.application.port.in.MarkRiderAlertReadUseCase;
import com.gresk.modules.rider.application.port.in.ProposeSubstitutionUseCase;
import com.gresk.modules.rider.application.port.in.PublishRiderUseCase;
import com.gresk.modules.rider.application.port.in.RemoveLineItemUseCase;
import com.gresk.modules.rider.application.port.in.SendRiderByEmailUseCase;
import com.gresk.modules.rider.application.port.in.SetLineItemFulfillmentUseCase;
import com.gresk.modules.rider.application.port.in.ShareRiderUseCase;
import com.gresk.modules.rider.application.port.in.ToggleChecklistEntryUseCase;
import com.gresk.modules.rider.application.port.in.UpdateChecklistUseCase;
import com.gresk.modules.rider.application.port.in.UpdateLineItemUseCase;
import com.gresk.modules.rider.application.port.in.UpdateRiderUseCase;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.model.Riders;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.StageElementType;
import com.gresk.modules.rider.infrastructure.web.mapper.ChecklistWebMapper;
import com.gresk.modules.rider.infrastructure.web.mapper.RiderWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.share.ShareLink;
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
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({RiderController.class, RiderLineItemController.class, RiderSharingController.class, PublicRiderController.class,
        ArtistRiderController.class, RiderChecklistController.class, RiderAlertController.class, RiderWebMapper.class, ChecklistWebMapper.class,
        SecurityContextService.class})
class RiderControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final String RIDERS = "/api/v1/riders";

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateRiderUseCase create;
    @MockitoBean private GetRiderUseCase getRider;
    @MockitoBean private ListRidersUseCase list;
    @MockitoBean private UpdateRiderUseCase update;
    @MockitoBean private PublishRiderUseCase publish;
    @MockitoBean private ArchiveRiderUseCase archive;
    @MockitoBean private CloneRiderUseCase cloneRider;
    @MockitoBean private AddLineItemUseCase addItem;
    @MockitoBean private UpdateLineItemUseCase updateItem;
    @MockitoBean private RemoveLineItemUseCase removeItem;
    @MockitoBean private SetLineItemFulfillmentUseCase fulfillment;
    @MockitoBean private ProposeSubstitutionUseCase propose;
    @MockitoBean private DecideSubstitutionUseCase decide;
    @MockitoBean private GenerateRiderPdfUseCase pdf;
    @MockitoBean private ShareRiderUseCase share;
    @MockitoBean private SendRiderByEmailUseCase email;
    @MockitoBean private GetPublicRiderUseCase publicRider;
    @MockitoBean private LinkRiderToEventUseCase link;
    @MockitoBean private GetEventChecklistUseCase getChecklist;
    @MockitoBean private UpdateChecklistUseCase updateChecklist;
    @MockitoBean private ToggleChecklistEntryUseCase toggle;
    @MockitoBean private GetRiderAlertsUseCase alerts;
    @MockitoBean private MarkRiderAlertReadUseCase markRead;
    @MockitoBean private GetPendingRidersUseCase pending;

    private final Rider rider = Riders.published(ARTIST, PROMOTER, Riders.item(RiderItemCategory.BACKLINE, "Ampli"));
    private final String url = RIDERS + "/" + rider.getId();
    private final String itemUrl = url + "/line-items/" + rider.getLineItems().getFirst().id();
    private final EventRiderChecklist checklist = EventRiderChecklist.create(new EventId(EVENT), rider);

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void crear_devuelve201ConSuDireccion() throws Exception {
        when(create.execute(any())).thenReturn(rider);
        when(cloneRider.execute(rider.getId().value(), PROMOTER)).thenReturn(rider);
        String body = "{\"artistId\":\"%s\",\"name\":\"Gira\",\"template\":\"dj-set\"}".formatted(ARTIST);
        mvc.perform(send(post(RIDERS), body)).andExpect(status().isCreated()).andExpect(header().string("Location", url))
                .andExpect(jsonPath("$.status").value("PUBLISHED")).andExpect(jsonPath("$.lineItems[0].fulfillmentSource").value("UNRESOLVED"))
                .andExpect(jsonPath("$.stageDimensions.widthMeters").value(8)).andExpect(jsonPath("$.staff[0].name").value("Ana"));
        mvc.perform(send(post(RIDERS + "/from-template"), body)).andExpect(status().isCreated());
        mvc.perform(mine(post(url + "/clone"))).andExpect(status().isCreated());
        verify(create).execute(new CreateRiderCommand(PROMOTER, ARTIST, "Gira", null));
        verify(create).execute(new CreateRiderCommand(PROMOTER, ARTIST, "Gira", "dj-set"));
    }

    @Test
    void lasListas_vanPorPaginasDe100ComoMucho() throws Exception {
        when(list.execute(any(), any(), any())).thenAnswer(call -> new PageResult<>(List.of(rider), call.getArgument(2), 7));
        when(alerts.execute(any(), any())).thenAnswer(call -> new PageResult<>(List.of(RiderAlert.create(PromoterId.of(PROMOTER), checklist, "Bolo")),
                call.getArgument(1), 1));
        for (String path : List.of(RIDERS, "/api/v1/artists/" + ARTIST + "/riders", "/api/v1/promoter/rider-alerts")) {
            mvc.perform(mine(get(path).param("size", "500"))).andExpect(status().isOk()).andExpect(jsonPath("$.size").value(100))
                    .andExpect(jsonPath("$.content.length()").value(1));
            mvc.perform(mine(get(path).param("page", "-1"))).andExpect(status().isBadRequest());
        }
        verify(list).execute(PROMOTER, null, PageQuery.of(0, 100));
        verify(list).execute(PROMOTER, ARTIST, PageQuery.of(0, 100));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "POST  | /riders                          | {\"name\":\"Sin artista\"}",
            "POST  | /riders                          | {\"artistId\":\"no\",\"name\":\"a\"}",
            "POST  | /riders/from-template            | {\"template\":\"\"}",
            "PUT   | /riders/x                        | {\"soundCheckDurationMinutes\":-5}",
            "PUT   | /riders/x                        | {\"staff\":[{\"role\":\"Voz\",\"name\":\"\"}]}",
            "PUT   | /riders/x                        | {\"staff\":[null]}",
            "PUT   | /riders/x                        | {\"stageElements\":[{\"type\":\"NAVE\",\"xPercent\":1,\"yPercent\":1}]}",
            "PUT   | /riders/x                        | {\"stageElements\":[{\"type\":\"PIANO\",\"xPercent\":101,\"yPercent\":1}]}",
            "PUT   | /riders/x                        | {\"stageDimensions\":{\"widthMeters\":10000}}",
            "POST  | /riders/x/line-items             | {\"category\":\"BACKLINE\",\"description\":\"a\",\"quantity\":0}",
            "POST  | /riders/x/line-items             | {\"category\":\"OTRA\",\"description\":\"a\",\"quantity\":1}",
            "PUT   | /riders/x/line-items/x           | {\"category\":\"BACKLINE\",\"quantity\":1}",
            "POST  | /riders/x/line-items/x/fulfillment           | {}",
            "POST  | /riders/x/line-items/x/substitution          | {\"proposedAlternative\":\"a\"}",
            "POST  | /riders/x/line-items/x/substitution/decision | {}",
            "POST  | /riders/x/email                  | {\"to\":\"no\",\"subject\":\"a\",\"message\":\"b\",\"attachPdf\":true}",
            "POST  | /events/x/rider                  | {}",
            "PUT   | /events/x/checklist              | {\"riderId\":\"no\"}",
            "GET   | /riders/no-es-un-id              | {}"})
    void datosNoValidos_devuelven400(String method, String path, String body) throws Exception {
        String real = "/api/v1" + (path.trim() + "/").replace("/x/", "/" + UUID.randomUUID() + "/").replace("/x/", "/" + UUID.randomUUID() + "/");
        mvc.perform(send(request(HttpMethod.valueOf(method.trim()), real.substring(0, real.length() - 1)), body)).andExpect(status().isBadRequest());
        verifyNoInteractions(create, update, addItem, updateItem, fulfillment, propose, decide, email, link, updateChecklist);
    }

    @Test
    void losDatosYLosItems_lleganAlCasoDeUso() throws Exception {
        when(getRider.execute(any(), any())).thenReturn(rider);
        when(update.execute(any())).thenReturn(rider);
        when(publish.execute(any(), any())).thenReturn(rider);
        when(archive.execute(any(), any(), eq(true))).thenReturn(rider);
        when(archive.execute(any(), any(), eq(false))).thenReturn(rider);
        when(addItem.execute(any(), any(), any())).thenReturn(rider.getLineItems().getFirst());
        when(updateItem.execute(any(), any(), any(), any())).thenReturn(rider);
        when(fulfillment.execute(any(), any(), any(), any())).thenReturn(rider);
        when(propose.execute(any())).thenReturn(rider);
        when(decide.execute(any(), any(), any(), eq(false))).thenReturn(rider);

        mvc.perform(mine(get(url))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(rider.getId().toString()));
        mvc.perform(send(put(url), "{\"name\":\"N\",\"staff\":[{\"role\":\"Voz\",\"name\":\"Ana\"}],\"stageDimensions\":{\"widthMeters\":8},"
                + "\"stageElements\":[{\"type\":\"PIANO\",\"xPercent\":1,\"yPercent\":2}]}")).andExpect(status().isOk());
        verify(update).execute(argThat(command -> command.staff().size() == 1 && !command.stageDimensions().hasDrumRiser()
                && command.stageElements().getFirst().type() == StageElementType.PIANO && command.soundCheck().isUnspecified()));
        mvc.perform(send(put(url), "{}")).andExpect(status().isOk());
        verify(update).execute(argThat(command -> command.staff() == null && command.stageDimensions() == null && command.stageElements() == null));
        for (String action : List.of("/publish", "/archive", "/restore")) mvc.perform(mine(post(url + action))).andExpect(status().isOk());

        String item = "{\"category\":\"BACKLINE\",\"description\":\"Ampli\",\"quantity\":2}";
        mvc.perform(send(post(url + "/line-items"), item)).andExpect(status().isCreated()).andExpect(header().string("Location", url));
        mvc.perform(send(put(itemUrl), item)).andExpect(status().isOk());
        mvc.perform(send(post(itemUrl + "/fulfillment"), "{\"fulfillmentSource\":\"VENUE_STOCK\"}")).andExpect(status().isOk());
        mvc.perform(send(post(itemUrl + "/substitution"), "{\"proposedAlternative\":\"Vox\",\"proposedBy\":\"PROMOTER\"}")).andExpect(status().isOk());
        mvc.perform(send(post(itemUrl + "/substitution/decision"), "{\"approve\":false}")).andExpect(status().isOk());
        mvc.perform(mine(delete(itemUrl))).andExpect(status().isNoContent());
    }

    @Test
    void compartir_descargarYEnviar() throws Exception {
        UUID id = rider.getId().value();
        rider.generateShareToken();
        when(share.open(any(), any(), any())).thenReturn(rider);
        when(share.find(id, PROMOTER)).thenReturn(new ShareLink(null, null, 0, null, null));
        when(pdf.execute(id, PROMOTER)).thenReturn(new RiderPdf(rider, new byte[]{1}));

        mvc.perform(mine(post(url + "/share-link"))).andExpect(status().isOk()).andExpect(jsonPath("$.shareToken").value(rider.getShareToken()));
        mvc.perform(send(post(url + "/share-link"), "{\"expiresInDays\":7}")).andExpect(status().isOk());
        verify(share).open(id, PROMOTER, null);
        verify(share).open(id, PROMOTER, 7);
        mvc.perform(mine(get(url + "/share-link"))).andExpect(status().isOk()).andExpect(jsonPath("$.expired").value(false));
        mvc.perform(mine(delete(url + "/share-link"))).andExpect(status().isNoContent());
        mvc.perform(mine(get(url + "/pdf"))).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"rider-" + id + ".pdf\""));

        String message = "{\"to\":\"sala@example.com\",\"subject\":\"a\",\"message\":\"b\",\"attachPdf\":%s,\"includeLink\":false}";
        mvc.perform(send(post(url + "/email"), message.formatted(true))).andExpect(status().isNoContent());
        mvc.perform(send(post(url + "/email"), message.formatted(false))).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INVALID_SEND_REQUEST"));
    }

    @Test
    void elEnlacePublico_seAbreSinCuenta_yNoEnsenaDatosInternos() throws Exception {
        UUID item = rider.getLineItems().getFirst().id();
        rider.proposeSubstitution(item, "Vox", EquipmentEquivalence.ProposedBy.PROMOTER, "Nota interna");
        when(publicRider.execute(rider.getId().value(), "token")).thenReturn(rider);
        mvc.perform(get(url + "/public/token")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Gira"))
                .andExpect(jsonPath("$.lineItems[0].approvedAlternative").isEmpty())
                .andExpect(jsonPath("$.promoterId").doesNotExist()).andExpect(jsonPath("$.artistId").doesNotExist())
                .andExpect(jsonPath("$.shareToken").doesNotExist()).andExpect(jsonPath("$.lineItems[0].fulfillmentSource").doesNotExist())
                .andExpect(jsonPath("$.lineItems[0].equivalence").doesNotExist());
        rider.decideSubstitution(item, true);
        mvc.perform(get(url + "/public/token")).andExpect(jsonPath("$.lineItems[0].approvedAlternative").value("Vox"));

        when(publicRider.execute(rider.getId().value(), "otro")).thenThrow(new RiderNotFoundException(rider.getId().value()));
        mvc.perform(get(url + "/public/otro")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RIDER_NOT_FOUND"));
    }

    @Test
    void elChecklistYSusAvisos() throws Exception {
        String event = "/api/v1/events/" + EVENT;
        UUID entry = checklist.getItems().getFirst().entryId();
        UUID alert = UUID.randomUUID();
        when(link.execute(EVENT, rider.getId().value(), PROMOTER)).thenReturn(checklist);
        when(getChecklist.execute(EVENT, PROMOTER)).thenReturn(new ChecklistReview(checklist, new ChecklistChanges(List.of("Luces"), List.of(), List.of())));
        when(updateChecklist.execute(eq(EVENT), any(), eq(PROMOTER))).thenReturn(checklist);
        when(toggle.execute(eq(EVENT), eq(entry), eq(PROMOTER), any())).thenReturn(checklist);
        when(markRead.execute(alert, PROMOTER)).thenReturn(RiderAlert.create(PromoterId.of(PROMOTER), checklist, "Bolo"));
        when(pending.execute(PROMOTER)).thenReturn(List.of(new PendingRider(EVENT, "Bolo", Instant.now(), rider.getId().value(), "Gira", 1, 1, 0)));
        String body = "{\"riderId\":\"" + rider.getId() + "\"}";

        mvc.perform(send(post(event + "/rider"), body)).andExpect(status().isCreated()).andExpect(header().string("Location", event + "/checklist"));
        mvc.perform(mine(get(event + "/checklist"))).andExpect(status().isOk()).andExpect(jsonPath("$.changes.added[0]").value("Luces"))
                .andExpect(jsonPath("$.items[0].category").value("BACKLINE"));
        mvc.perform(mine(put(event + "/checklist"))).andExpect(status().isOk());
        mvc.perform(send(put(event + "/checklist"), body)).andExpect(status().isOk());
        verify(updateChecklist).execute(EVENT, null, PROMOTER);
        verify(updateChecklist).execute(EVENT, rider.getId().value(), PROMOTER);
        mvc.perform(mine(patch(event + "/checklist/" + entry + "/confirm"))).andExpect(status().isOk());
        mvc.perform(send(patch(event + "/checklist/" + entry + "/confirm"), "{\"confirmedNotes\":\"ok\"}")).andExpect(status().isOk());
        verify(toggle).execute(EVENT, entry, PROMOTER, "ok");
        mvc.perform(mine(patch("/api/v1/promoter/rider-alerts/" + alert + "/read"))).andExpect(status().isOk());
        mvc.perform(mine(get("/api/v1/promoter/pending-riders"))).andExpect(status().isOk()).andExpect(jsonPath("$[0].eventTitle").value("Bolo"));
    }

    @Test
    void soloParaPromotoras() throws Exception {
        for (String path : List.of(RIDERS, url, url + "/pdf", url + "/share-link", "/api/v1/artists/" + ARTIST + "/riders",
                "/api/v1/events/" + EVENT + "/checklist", "/api/v1/promoter/rider-alerts", "/api/v1/promoter/pending-riders")) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        }
        mvc.perform(delete(itemUrl).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
    }
}
