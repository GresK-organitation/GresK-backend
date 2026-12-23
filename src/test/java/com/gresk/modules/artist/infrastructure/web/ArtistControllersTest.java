package com.gresk.modules.artist.infrastructure.web;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;
import com.gresk.modules.artist.application.dto.profile.ArtistWithSummary;
import com.gresk.modules.artist.application.port.in.documents.ListDocumentExpiryAlertsUseCase;
import com.gresk.modules.artist.application.port.in.documents.MarkDocumentExpiryAlertReadUseCase;
import com.gresk.modules.artist.application.port.in.epk.AddEpkAssetVersionUseCase;
import com.gresk.modules.artist.application.port.in.epk.ArchiveEpkAssetUseCase;
import com.gresk.modules.artist.application.port.in.epk.GenerateEpkShareLinkUseCase;
import com.gresk.modules.artist.application.port.in.epk.ListEpkAssetsUseCase;
import com.gresk.modules.artist.application.port.in.epk.ResolvePublicEpkDownloadUseCase;
import com.gresk.modules.artist.application.port.in.epk.RevokeEpkShareLinkUseCase;
import com.gresk.modules.artist.application.port.in.epk.UploadEpkAssetUseCase;
import com.gresk.modules.artist.application.port.in.explore.GetArtistExploreProfileUseCase;
import com.gresk.modules.artist.application.port.in.explore.UpdateArtistExploreProfileUseCase;
import com.gresk.modules.artist.application.port.in.metrics.GetArtistSpotifyMetricsUseCase;
import com.gresk.modules.artist.application.port.in.metrics.GetArtistTourHistoryUseCase;
import com.gresk.modules.artist.application.port.in.metrics.GetArtistTractionUseCase;
import com.gresk.modules.artist.application.port.in.profile.CreateArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.DeleteArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.GetArtistUseCase;
import com.gresk.modules.artist.application.port.in.profile.ListMyArtistsUseCase;
import com.gresk.modules.artist.application.port.in.profile.SearchSpotifyArtistsUseCase;
import com.gresk.modules.artist.application.port.in.profile.UpdateArtistStatusUseCase;
import com.gresk.modules.artist.application.port.in.roster.AddBandMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.AddRosterMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.DeactivateRosterMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.ListBandMembersUseCase;
import com.gresk.modules.artist.application.port.in.roster.ListRosterMembersUseCase;
import com.gresk.modules.artist.application.port.in.roster.UpdateBandMemberDocumentUseCase;
import com.gresk.modules.artist.application.port.in.roster.UpdateRosterMemberUseCase;
import com.gresk.modules.artist.application.usecase.Artists;
import com.gresk.modules.artist.domain.exception.documents.DocumentExpiryAlertNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkExpiredException;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.model.metrics.CityAudience;
import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import com.gresk.modules.artist.domain.model.metrics.TractionSource;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.model.profile.NextGig;
import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BillingDetails;
import com.gresk.modules.artist.domain.model.roster.ContactRole;
import com.gresk.modules.artist.domain.model.roster.RosterContact;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.infrastructure.web.documents.DocumentExpiryAlertController;
import com.gresk.modules.artist.infrastructure.web.epk.EpkAssetController;
import com.gresk.modules.artist.infrastructure.web.epk.EpkPublicController;
import com.gresk.modules.artist.infrastructure.web.explore.ArtistExploreProfileController;
import com.gresk.modules.artist.infrastructure.web.mapper.documents.DocumentExpiryAlertWebMapper;
import com.gresk.modules.artist.infrastructure.web.mapper.epk.EpkWebMapper;
import com.gresk.modules.artist.infrastructure.web.mapper.profile.ArtistWebMapper;
import com.gresk.modules.artist.infrastructure.web.mapper.roster.RosterWebMapper;
import com.gresk.modules.artist.infrastructure.web.metrics.ArtistMetricsController;
import com.gresk.modules.artist.infrastructure.web.profile.ArtistController;
import com.gresk.modules.artist.infrastructure.web.roster.BandMemberController;
import com.gresk.modules.artist.infrastructure.web.roster.RosterMemberController;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.valueobject.Name;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({ArtistController.class, ArtistMetricsController.class, ArtistExploreProfileController.class, EpkAssetController.class,
        EpkPublicController.class, BandMemberController.class, RosterMemberController.class, DocumentExpiryAlertController.class,
        ArtistWebMapper.class, EpkWebMapper.class, RosterWebMapper.class, DocumentExpiryAlertWebMapper.class, SecurityContextService.class})
class ArtistControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String ARTISTS = "/api/v1/artists";
    private static final String ARTIST = ARTISTS + "/" + ID;
    private static final String ALERTS = "/api/v1/promoter/document-expiry-alerts";
    private static final String SHEET = """
            {"name": "Mourn", "origin": "Barcelona", "genres": ["INDIE"], "bio": "Bio", "status": "AVAILABLE", "contact": "a@example.com"}""";
    private static final String CONTACT = "{\"name\": \"Marta\", \"role\": \"MANAGEMENT\", \"phone\": \"600\", \"primary\": true}";

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateArtistUseCase createArtist;
    @MockitoBean private ListMyArtistsUseCase listArtists;
    @MockitoBean private GetArtistUseCase getArtist;
    @MockitoBean private UpdateArtistStatusUseCase updateStatus;
    @MockitoBean private DeleteArtistUseCase deleteArtist;
    @MockitoBean private SearchSpotifyArtistsUseCase searchSpotify;
    @MockitoBean private GetArtistSpotifyMetricsUseCase getMetrics;
    @MockitoBean private GetArtistTractionUseCase getTraction;
    @MockitoBean private GetArtistTourHistoryUseCase getTourHistory;
    @MockitoBean private GetArtistExploreProfileUseCase getExplore;
    @MockitoBean private UpdateArtistExploreProfileUseCase updateExplore;
    @MockitoBean private UploadEpkAssetUseCase uploadAsset;
    @MockitoBean private AddEpkAssetVersionUseCase addVersion;
    @MockitoBean private ListEpkAssetsUseCase listAssets;
    @MockitoBean private ArchiveEpkAssetUseCase archiveAsset;
    @MockitoBean private GenerateEpkShareLinkUseCase generateLink;
    @MockitoBean private RevokeEpkShareLinkUseCase revokeLink;
    @MockitoBean private ResolvePublicEpkDownloadUseCase resolveDownload;
    @MockitoBean private AddBandMemberUseCase addMusician;
    @MockitoBean private ListBandMembersUseCase listMusicians;
    @MockitoBean private UpdateBandMemberDocumentUseCase updateDocument;
    @MockitoBean private AddRosterMemberUseCase addContact;
    @MockitoBean private ListRosterMembersUseCase listContacts;
    @MockitoBean private UpdateRosterMemberUseCase updateContact;
    @MockitoBean private DeactivateRosterMemberUseCase deactivateContact;
    @MockitoBean private ListDocumentExpiryAlertsUseCase listAlerts;
    @MockitoBean private MarkDocumentExpiryAlertReadUseCase markRead;
    @MockitoBean private RawFileStoragePort storage;
    @MockitoBean private ImageUrlResolverPort images;

    private static MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, String content) {
        return request.contentType(MediaType.APPLICATION_JSON).content(content);
    }

    private static MockMultipartFile pdf() {
        return new MockMultipartFile("file", "dosier.pdf", "application/pdf", "%PDF-1.4 dosier".getBytes(StandardCharsets.US_ASCII));
    }

    private ResultActions as(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(promoter(PROMOTER)));
    }

    @Test
    void alta_devuelve201ConSuDireccionYLaIdentidadDelToken() throws Exception {
        Artist artist = Artists.of(PROMOTER, "Mourn");
        when(createArtist.execute(any())).thenReturn(artist);

        as(multipart(ARTISTS).file(json("data", SHEET)).file(image("image")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", ARTISTS + "/" + artist.getId().value()))
                .andExpect(jsonPath("$.feeMin").value(800))
                .andExpect(jsonPath("$.imageUrl").isEmpty())
                .andExpect(jsonPath("$.spotifyLinked").value(false));
        verify(createArtist).execute(argThat(command -> command.promoterId().equals(PROMOTER) && !command.photo().isEmpty()));
    }

    @Test
    void alta_validaLosDatosYLaFoto() throws Exception {
        for (String bad : List.of("{}", SHEET.replace("Mourn", "M"), SHEET.replace("[\"INDIE\"]", "[]"), SHEET.replace("Bio", "x".repeat(601)))) {
            as(multipart(ARTISTS).file(json("data", bad))).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        }
        as(multipart(ARTISTS).file(json("data", SHEET.replace("AVAILABLE", "OTRO")))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
        as(multipart(ARTISTS).file(json("data", SHEET)).file(new MockMultipartFile("image", "foto.png", "image/png", new byte[]{1, 2})))
                .andExpect(status().isUnprocessableEntity());
        verifyNoInteractions(createArtist);
    }

    @Test
    void cartera_vaPaginadaConLaActividad() throws Exception {
        NextGig next = new NextGig(NextGig.Kind.BOOKING, ID, "Sala Apolo", "Barcelona", Instant.parse("2027-03-12T20:30:00Z"));
        when(listArtists.execute(PROMOTER, new PageQuery(1, 100))).thenReturn(new PageResult<>(
                List.of(new ArtistWithSummary(Artists.onSpotify(PROMOTER, "Mourn", "sp1"), new ArtistSummary(next, null, 2, 1))),
                new PageQuery(1, 100), 101));

        as(get(ARTISTS + "/me").param("page", "1").param("size", "500")).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(101))
                .andExpect(jsonPath("$.content[0].spotifyArtistId").value("sp1"))
                .andExpect(jsonPath("$.content[0].summary.nextKind").value("BOOKING"))
                .andExpect(jsonPath("$.content[0].summary.nextDate").value("2027-03-12T20:30:00Z"))
                .andExpect(jsonPath("$.content[0].summary.pendingDocAlerts").value(2));
    }

    @Test
    void ficha_seConsultaSeCambiaYSeBorra() throws Exception {
        when(getArtist.execute(ID, PROMOTER)).thenThrow(new ArtistNotFoundException(ArtistId.of(ID)));
        when(updateStatus.execute(ID, PROMOTER, ArtistStatus.CONFIRMED)).thenReturn(Artists.of(PROMOTER, "Mourn"));

        as(get(ARTIST)).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ARTIST_NOT_FOUND"));
        as(get(ARTISTS + "/no-es-un-id")).andExpect(status().isBadRequest());
        as(body(patch(ARTIST + "/status"), "{\"status\": \"CONFIRMED\"}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").isEmpty());
        as(body(patch(ARTIST + "/status"), "{}")).andExpect(status().isBadRequest());
        as(delete(ARTIST)).andExpect(status().isNoContent());
        verify(deleteArtist).execute(ID, PROMOTER);
    }

    @Test
    void spotify_exigeUnNombre() throws Exception {
        when(searchSpotify.execute("mourn")).thenReturn(List.of(new SpotifyArtistSuggestion("sp1", "Mourn", null, List.of("indie"), 38, 900)));

        as(get(ARTISTS + "/spotify/search").param("name", "mourn")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].popularity").value(38));
        as(get(ARTISTS + "/spotify/search").param("name", " ")).andExpect(status().isBadRequest());
        as(get(ARTISTS + "/spotify/search")).andExpect(status().isBadRequest());
    }

    @Test
    void metricas_deSpotifyBandsintownYConciertos() throws Exception {
        ArtistId id = ArtistId.of(ID);
        LocalDate day = LocalDate.parse("2026-12-20");
        when(getMetrics.execute(ID, PROMOTER)).thenReturn(ArtistMetricsSnapshot.of(id, day, new ArtistMetricsReading(41, 900, null, 7)));
        when(getTraction.execute(ID, PROMOTER)).thenReturn(new ArtistTractionSnapshot(UUID.randomUUID(), id, day, 1500, null,
                List.of(new CityAudience("Girona", "España", 80, TractionSource.MANUAL)), Instant.now()));
        when(getTourHistory.execute(ID, PROMOTER)).thenReturn(List.of(new TourPerformanceRecord(ID, "Gira", day, "Girona", "Sala", 100, 1,
                null, null, null, null, null, "NO_CONTRACT")));

        as(get(ARTIST + "/spotify-metrics")).andExpect(status().isOk()).andExpect(jsonPath("$.spotifyPopularity").value(41))
                .andExpect(jsonPath("$.snapshotDate").value("2026-12-20"));
        as(get(ARTIST + "/traction")).andExpect(status().isOk()).andExpect(jsonPath("$.bandsintownFollowers").value(1500))
                .andExpect(jsonPath("$.geographicTraction[0].source").value("MANUAL"));
        as(get(ARTIST + "/tour-history")).andExpect(status().isOk()).andExpect(jsonPath("$[0].grossRevenue").isEmpty())
                .andExpect(jsonPath("$[0].contractStatus").value("NO_CONTRACT"));
    }

    @Test
    void explora_seConsultaYSeCambia() throws Exception {
        when(getExplore.execute(ID, PROMOTER)).thenReturn(ArtistExploreProfile.defaults());
        when(updateExplore.execute(eq(ID), eq(PROMOTER), any())).thenAnswer(call -> call.getArgument(2));

        as(get(ARTIST + "/explore-profile")).andExpect(status().isOk()).andExpect(jsonPath("$.visible").value(true));
        as(body(put(ARTIST + "/explore-profile"), "{\"styleTags\": [\"post-punk\"]}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.visible").value(true)).andExpect(jsonPath("$.styleTags[0]").value("post-punk"));
        as(body(put(ARTIST + "/explore-profile"), "{\"styleTags\": [\"a\", \"b\", \"c\", \"d\"]}")).andExpect(status().isUnprocessableEntity());
        as(body(put(ARTIST + "/explore-profile"), "{\"city\": \"" + "x".repeat(101) + "\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void epk_subeVersionaYComparte() throws Exception {
        EpkAsset asset = EpkAsset.create(ArtistId.of(ID), PromoterId.of(PROMOTER), EpkAssetType.DOSSIER, "Dosier", AssetId.of("a"), "d.pdf",
                "application/pdf", 9, PROMOTER.toString());
        String url = ARTIST + "/epk/" + asset.getId().value();
        when(uploadAsset.execute(any())).thenReturn(asset);
        when(addVersion.execute(any())).thenReturn(asset);
        when(listAssets.execute(ID, PROMOTER)).thenReturn(List.of(asset));
        when(storage.resolveUrl(any())).thenReturn("https://files.example/a");
        when(generateLink.execute(any())).thenReturn(
                EpkShareLink.issue(asset.getId(), 1, asset.getPromoterId(), Duration.ofHours(1), null, PROMOTER.toString()));

        as(multipart(ARTIST + "/epk").file(pdf()).file(json("data", "{\"type\": \"DOSSIER\", \"label\": \"Dosier\"}")))
                .andExpect(status().isCreated()).andExpect(header().string("Location", url))
                .andExpect(jsonPath("$.versions[0].downloadUrl").value("https://files.example/a"));
        as(multipart(ARTIST + "/epk").file(pdf()).file(json("data", "{\"type\": \"DOSSIER\", \"label\": \"\"}"))).andExpect(status().isBadRequest());
        as(multipart(url + "/versions").file(pdf())).andExpect(status().isCreated());
        as(multipart(url + "/versions").file(new MockMultipartFile("file", "virus.exe", null, new byte[]{'M', 'Z'})))
                .andExpect(status().isUnprocessableEntity());
        as(get(ARTIST + "/epk")).andExpect(status().isOk()).andExpect(jsonPath("$[0].type").value("DOSSIER"));
        as(post(url + "/archive")).andExpect(status().isNoContent());
        as(body(post(url + "/share-link"), "{\"expiresInHours\": 72}")).andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/v1/public/epk/")));
        for (String bad : List.of("{\"expiresInHours\": 0}", "{\"expiresInHours\": 8761}", "{\"expiresInHours\": 1, \"maxDownloads\": 0}")) {
            as(body(post(url + "/share-link"), bad)).andExpect(status().isBadRequest());
        }
        as(post(ARTIST + "/epk/share-link/" + ID + "/revoke")).andExpect(status().isNoContent());
        verify(revokeLink).execute(ID, ID, PROMOTER);
    }

    @Test
    void epkPublico_redirigeSinCuentaYAvisaSiHaCaducado() throws Exception {
        when(resolveDownload.execute("bueno")).thenReturn("https://files.example/a");
        when(resolveDownload.execute("viejo")).thenThrow(new EpkShareLinkExpiredException(EpkShareLinkId.generate()));

        mvc.perform(get("/api/v1/public/epk/bueno")).andExpect(status().isFound())
                .andExpect(header().string("Location", "https://files.example/a"));
        mvc.perform(get("/api/v1/public/epk/viejo")).andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value("EPK_SHARE_LINK_EXPIRED"));
    }

    @Test
    void musicos_yDocumentos() throws Exception {
        BandMember nora = BandMember.create(ArtistId.of(ID), PromoterId.of(PROMOTER), Name.of("Nora"), null);
        nora.addOrRenewDocument(IdentityDocument.of(IdentityDocumentType.PASSPORT, "X1", "España", null));
        when(addMusician.execute(any())).thenReturn(nora);
        when(listMusicians.execute(ID, PROMOTER)).thenReturn(List.of(nora));
        when(updateDocument.execute(any())).thenReturn(nora);
        String url = ARTIST + "/band-members/" + nora.getId().value();

        as(body(post(ARTIST + "/band-members"), "{\"name\": \"Nora\"}")).andExpect(status().isCreated())
                .andExpect(header().string("Location", url)).andExpect(jsonPath("$.roleInBand").isEmpty());
        as(body(post(ARTIST + "/band-members"), "{\"roleInBand\": \"Bajo\"}")).andExpect(status().isBadRequest());
        as(get(ARTIST + "/band-members")).andExpect(status().isOk()).andExpect(jsonPath("$[0].documents[0].documentType").value("PASSPORT"));
        as(body(put(url + "/documents"), "{\"documentType\": \"PASSPORT\", \"documentNumber\": \"X1\", \"issuingCountry\": \"España\"}"))
                .andExpect(status().isOk());
        as(body(put(url + "/documents"), "{\"documentType\": \"CARNET\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void equipo_seAnadeSeCambiaYSeDesactiva() throws Exception {
        RosterMember marta = RosterMember.create(ArtistId.of(ID), PromoterId.of(PROMOTER), new RosterContact(Name.of("Marta"),
                ContactRole.MANAGEMENT, "600", null, new BillingDetails(null, null, null, null)), true);
        when(addContact.execute(any())).thenReturn(marta);
        when(listContacts.execute(ID, PROMOTER)).thenReturn(List.of(marta));
        when(updateContact.execute(any())).thenReturn(marta);
        when(deactivateContact.execute(ID, marta.getId().value(), PROMOTER)).thenReturn(marta);
        String url = ARTIST + "/roster/" + marta.getId().value();

        as(body(post(ARTIST + "/roster"), CONTACT)).andExpect(status().isCreated()).andExpect(header().string("Location", url))
                .andExpect(jsonPath("$.email").isEmpty()).andExpect(jsonPath("$.primary").value(true));
        as(body(post(ARTIST + "/roster"), CONTACT.replace("600", "6".repeat(31)))).andExpect(status().isBadRequest());
        as(get(ARTIST + "/roster")).andExpect(status().isOk()).andExpect(jsonPath("$[0].role").value("MANAGEMENT"));
        as(body(put(url), CONTACT)).andExpect(status().isOk());
        verify(updateContact).execute(argThat(command -> !command.active() && command.primary()));
        as(post(url + "/deactivate")).andExpect(status().isOk());
    }

    @Test
    void avisos_vanPaginadosYSeMarcanComoLeidos() throws Exception {
        BandMember nora = BandMember.create(ArtistId.of(ID), PromoterId.of(PROMOTER), Name.of("Nora"), null);
        LocalDate today = LocalDate.now();
        DocumentExpiryAlertDetails details = new DocumentExpiryAlertDetails(DocumentExpiryAlert.of(nora,
                IdentityDocument.of(IdentityDocumentType.PASSPORT, "SECRETO", "España", today), today), "Mourn", "Nora");
        when(listAlerts.execute(PROMOTER, new PageQuery(0, 20))).thenReturn(new PageResult<>(List.of(details), new PageQuery(0, 20), 1));
        when(markRead.execute(ID, PROMOTER)).thenThrow(new DocumentExpiryAlertNotFoundException(DocumentExpiryAlertId.of(ID)));

        as(get(ALERTS)).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].bandMemberName").value("Nora"))
                .andExpect(content().string(not(containsString("SECRETO"))));
        as(patch(ALERTS + "/" + ID + "/read")).andExpect(status().isNotFound());
    }

    @Test
    void soloParaPromotoras() throws Exception {
        for (String url : List.of(ARTISTS + "/me", ARTIST, ARTIST + "/spotify-metrics", ARTIST + "/traction", ARTIST + "/tour-history",
                ARTIST + "/explore-profile", ARTIST + "/epk", ARTIST + "/band-members", ARTIST + "/roster", ALERTS)) {
            mvc.perform(get(url).with(fan(PROMOTER))).andExpect(status().isForbidden());
            mvc.perform(get(url)).andExpect(status().isUnauthorized());
        }
    }
}
