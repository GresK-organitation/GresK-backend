package com.gresk.modules.journal.infrastructure.web;

import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.application.command.JournalEntrySheet;
import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;
import com.gresk.modules.journal.application.dto.BulkCreateResult;
import com.gresk.modules.journal.application.dto.ReportedJournalEntry;
import com.gresk.modules.journal.application.port.in.AddJournalMediaUseCase;
import com.gresk.modules.journal.application.port.in.CreateJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.DeleteJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.GetJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.GetSuggestedRatingCriteriaUseCase;
import com.gresk.modules.journal.application.port.in.ImportJournalEntriesUseCase;
import com.gresk.modules.journal.application.port.in.ListEventJournalUseCase;
import com.gresk.modules.journal.application.port.in.ListFollowingJournalUseCase;
import com.gresk.modules.journal.application.port.in.ListJournalReportsUseCase;
import com.gresk.modules.journal.application.port.in.ListMyJournalEntriesUseCase;
import com.gresk.modules.journal.application.port.in.RemoveJournalMediaUseCase;
import com.gresk.modules.journal.application.port.in.ReportJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.ResolveJournalReportsUseCase;
import com.gresk.modules.journal.application.port.in.UpdateJournalEntryUseCase;
import com.gresk.modules.journal.application.query.ListMyJournalEntriesQuery;
import com.gresk.modules.journal.domain.exception.JournalEntryNotFoundException;
import com.gresk.modules.journal.domain.exception.JournalReportNotFoundException;
import com.gresk.modules.journal.domain.model.ApproxDate;
import com.gresk.modules.journal.domain.model.DatePrecision;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryContent;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.modules.journal.domain.model.RatingCriterion;
import com.gresk.modules.journal.infrastructure.web.mapper.JournalWebMapper;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.port.out.VideoUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({JournalEntryController.class, JournalSocialController.class, JournalReportAdminController.class, JournalWebMapper.class,
        SecurityContextService.class})
class JournalControllerTest {

    private static final UUID ME = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final String ENTRIES = "/api/v1/journal/entries";
    private static final String REPORTS = "/api/v1/admin/journal-reports";
    private static final JournalEntry ENTRY = JournalEntry.create(UserId.of(ME), JournalEntrySource.MANUAL,
            new JournalEntryContent("Radiohead", null, new ApproxDate(LocalDate.of(2019, 1, 1), DatePrecision.YEAR), "Apolo", "Barcelona", null,
                    "Bien", List.of(new RatingCriterion("Luces", 5)), MusicGenre.ROCK, JournalVisibility.PUBLIC));
    private static final UUID ID = ENTRY.getId().value();

    static {
        ENTRY.addPhoto(AssetId.of("foto"));
        ENTRY.addVideo(AssetId.of("clip"), 12);
    }

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateJournalEntryUseCase createEntry;
    @MockitoBean private ImportJournalEntriesUseCase importEntries;
    @MockitoBean private UpdateJournalEntryUseCase updateEntry;
    @MockitoBean private DeleteJournalEntryUseCase deleteEntry;
    @MockitoBean private GetJournalEntryUseCase getEntry;
    @MockitoBean private ListMyJournalEntriesUseCase listMine;
    @MockitoBean private AddJournalMediaUseCase addMedia;
    @MockitoBean private RemoveJournalMediaUseCase removeMedia;
    @MockitoBean private GetSuggestedRatingCriteriaUseCase suggestCriteria;
    @MockitoBean private ListFollowingJournalUseCase listFollowing;
    @MockitoBean private ListEventJournalUseCase listByEvent;
    @MockitoBean private ReportJournalEntryUseCase reportEntry;
    @MockitoBean private ListJournalReportsUseCase listReports;
    @MockitoBean private ResolveJournalReportsUseCase resolveReports;
    @MockitoBean private ImageUrlResolverPort images;
    @MockitoBean private VideoUrlResolverPort videos;

    @Test
    void sinSesionNoSeEntraYSoloUnAdministradorModera() throws Exception {
        mvc.perform(get(ENTRIES + "/mine")).andExpect(status().isUnauthorized());
        mvc.perform(get(REPORTS).with(fan(ME))).andExpect(status().isForbidden());
        mvc.perform(post(REPORTS + "/" + ID + "/remove").with(fan(ME))).andExpect(status().isForbidden());
    }

    @Test
    void escribir_devuelve201ConSuDireccion() throws Exception {
        when(createEntry.execute(new CreateJournalEntryCommand(ME, JournalEntrySource.MANUAL, new JournalEntrySheet("Radiohead", null,
                LocalDate.of(2019, 1, 1), DatePrecision.YEAR, null, null, null, null, List.of(), null, JournalVisibility.PRIVATE))))
                .thenReturn(ENTRY);
        when(images.resolveOrDefault(any())).thenReturn("https://fotos.test/1.jpg");
        when(videos.resolveOrNull(any())).thenReturn("https://videos.test/1.mp4");

        mvc.perform(post(ENTRIES).with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"artistName\": \"Radiohead\", \"date\": \"2019-01-01\", \"datePrecision\": \"YEAR\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", ENTRIES + "/" + ID))
                .andExpect(jsonPath("$.date").value("2019-01-01")).andExpect(jsonPath("$.genre").value("ROCK"))
                .andExpect(jsonPath("$.criteria[0].label").value("Luces"))
                .andExpect(jsonPath("$.media[0].url").value("https://fotos.test/1.jpg"))
                .andExpect(jsonPath("$.media[1].url").value("https://videos.test/1.mp4"))
                .andExpect(jsonPath("$.media[1].durationSeconds").value(12));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"artistName\": \"Radiohead\", \"datePrecision\": \"YEAR\"}",
            "{\"artistName\": \"Radiohead\", \"date\": \"2019-01-01\", \"datePrecision\": \"SIGLO\"}",
            "{\"artistId\": \"no-es-un-id\", \"date\": \"2019-01-01\", \"datePrecision\": \"YEAR\"}",
            "{\"date\": \"2019-01-01\", \"datePrecision\": \"YEAR\", \"criteria\": [{\"label\": \"Luces\", \"value\": 6}]}"})
    void escribir_conDatosNoValidosDevuelve400(String body) throws Exception {
        mvc.perform(post(ENTRIES).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        verifyNoInteractions(createEntry);
    }

    @Test
    void importar_devuelveLasGuardadasYLasFallidas() throws Exception {
        when(importEntries.execute(any())).thenReturn(new BulkCreateResult(List.of(ENTRY), List.of(new BulkCreateResult.Failure(1, "Indica el artista"))));

        mvc.perform(post(ENTRIES + "/bulk").with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entries\": [{\"artistName\": \"Radiohead\", \"date\": \"2019-01-01\", \"datePrecision\": \"YEAR\"}]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.created.length()").value(1))
                .andExpect(jsonPath("$.failures[0].index").value(1)).andExpect(jsonPath("$.failures[0].reason").value("Indica el artista"));
        mvc.perform(post(ENTRIES + "/bulk").with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{\"entries\": []}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void corregirYLeer() throws Exception {
        when(updateEntry.execute(any())).thenReturn(ENTRY);
        when(getEntry.execute(ID, ME)).thenReturn(ENTRY).thenThrow(new JournalEntryNotFoundException());

        mvc.perform(put(ENTRIES + "/" + ID).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content(
                        "{\"artistName\": \"Radiohead\", \"date\": \"2019-01-01\", \"datePrecision\": \"YEAR\", \"visibility\": \"PUBLIC\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.artistName").value("Radiohead"));
        mvc.perform(put(ENTRIES + "/" + ID).with(fan(ME)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"artistName\": \"Radiohead\", \"date\": \"2019-01-01\", \"datePrecision\": \"YEAR\"}")).andExpect(status().isBadRequest());
        mvc.perform(get(ENTRIES + "/" + ID).with(fan(ME))).andExpect(status().isOk()).andExpect(jsonPath("$.entryId").value(ID.toString()));
        mvc.perform(get(ENTRIES + "/" + ID).with(fan(ME))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("JOURNAL_ENTRY_NOT_FOUND"));
    }

    @Test
    void miDiario_vaPaginadoYConFiltros() throws Exception {
        when(listMine.execute(new ListMyJournalEntriesQuery(ME, null, MusicGenre.ROCK, LocalDate.of(2019, 1, 1), null, PAGE)))
                .thenReturn(new PageResult<>(List.of(ENTRY), PAGE, 1));

        mvc.perform(get(ENTRIES + "/mine").param("genre", "ROCK").param("dateFrom", "2019-01-01").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.content[0].venueName").value("Apolo"));
        mvc.perform(get(ENTRIES + "/mine").param("genre", "RUIDO").with(fan(ME))).andExpect(status().isBadRequest());
    }

    @Test
    void fotos_seComprueban_yDevuelven201() throws Exception {
        when(addMedia.execute(any())).thenReturn(ENTRY);

        mvc.perform(multipart(ENTRIES + "/" + ID + "/media").file(image("file")).param("mediaType", "PHOTO").with(fan(ME)))
                .andExpect(status().isCreated()).andExpect(header().string("Location", ENTRIES + "/" + ID));
        mvc.perform(multipart(ENTRIES + "/" + ID + "/media").file(image("file")).param("mediaType", "VIDEO").with(fan(ME)))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("INVALID_FILE"));
        mvc.perform(delete(ENTRIES + "/" + ID + "/media/" + ME).with(fan(ME))).andExpect(status().isNoContent());
        verify(removeMedia).execute(ID, ME, ME);
        mvc.perform(delete(ENTRIES + "/" + ID).with(fan(ME))).andExpect(status().isNoContent());
        verify(deleteEntry).execute(ID, ME);
    }

    @Test
    void criteriosSugeridos() throws Exception {
        when(suggestCriteria.execute(MusicGenre.JAZZ)).thenReturn(List.of("Improvisación"));
        mvc.perform(get("/api/v1/journal/rating-templates").param("genre", "JAZZ").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[0]").value("Improvisación"));
    }

    @Test
    void miGente_yReportar() throws Exception {
        when(listFollowing.execute(ME)).thenReturn(List.of(new AuthoredJournalEntry(ENTRY, "Laura")));
        when(listByEvent.execute(ID, ME)).thenReturn(List.of(new AuthoredJournalEntry(ENTRY, "Marc")));

        mvc.perform(get("/api/v1/journal/following").with(fan(ME))).andExpect(status().isOk()).andExpect(jsonPath("$[0].authorName").value("Laura"));
        mvc.perform(get("/api/v1/journal/events/" + ID).with(fan(ME))).andExpect(status().isOk()).andExpect(jsonPath("$[0].authorName").value("Marc"));
        mvc.perform(post(ENTRIES + "/" + ID + "/reports").with(fan(ME))).andExpect(status().isNoContent());
        verify(reportEntry).execute(ID, ME);
    }

    @Test
    void unAdministradorRetiraODescarta() throws Exception {
        when(listReports.execute(PAGE)).thenReturn(new PageResult<>(
                List.of(new ReportedJournalEntry(new PendingJournalReport(ENTRY.getId(), 3, Instant.EPOCH), ENTRY, "Laura")), PAGE, 1));
        doThrow(new JournalReportNotFoundException()).when(resolveReports).dismiss(any(), any());

        mvc.perform(get(REPORTS).with(admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].reportCount").value(3)).andExpect(jsonPath("$.total").value(1));
        mvc.perform(post(REPORTS + "/" + ID + "/remove").with(admin())).andExpect(status().isNoContent());
        mvc.perform(post(REPORTS + "/" + ID + "/dismiss").with(admin())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("JOURNAL_REPORT_NOT_FOUND"));
    }
}
