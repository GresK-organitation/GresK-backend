package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.application.port.in.GenerateMusicDnaCardUseCase;
import com.gresk.modules.musicdna.application.port.in.GetEventAudienceDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.GetMyMusicDnaHistoryUseCase;
import com.gresk.modules.musicdna.application.port.in.GetMyMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.GetSharedMusicDnaCardUseCase;
import com.gresk.modules.musicdna.application.port.in.GetUserMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.RecordMusicDnaCardShareUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotFoundException;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import com.gresk.modules.musicdna.domain.model.AudienceDnaInsight;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.MusicDnaFixtures;
import com.gresk.modules.musicdna.domain.model.ShareChannel;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.infrastructure.web.mapper.MusicDnaCardWebMapper;
import com.gresk.modules.musicdna.infrastructure.web.mapper.MusicDnaWebMapper;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({MusicDnaController.class, MusicDnaCardController.class, EventAudienceDnaController.class, MusicDnaWebMapper.class,
        MusicDnaCardWebMapper.class, SecurityContextService.class})
class MusicDnaControllersTest {

    private static final UUID FAN = UUID.randomUUID();
    private static final UserId FAN_ID = UserId.of(FAN);
    private static final UserMusicDna DNA = MusicDnaFixtures.dna(FAN_ID, 4);
    private static final MusicDnaCard CARD = MusicDnaCard.issue(AssetId.of("musicdna/cards/1"), DNA);
    private static final String MINE = "/api/v1/users/me/music-dna";
    private static final String CARD_URL = "/api/v1/music-dna/cards/" + CARD.shareToken();

    @Autowired private MockMvc mvc;
    @MockitoBean private GetMyMusicDnaUseCase getMine;
    @MockitoBean private GetUserMusicDnaUseCase getOther;
    @MockitoBean private GetMyMusicDnaHistoryUseCase getHistory;
    @MockitoBean private GenerateMusicDnaCardUseCase generate;
    @MockitoBean private GetSharedMusicDnaCardUseCase getShared;
    @MockitoBean private RecordMusicDnaCardShareUseCase recordShare;
    @MockitoBean private GetEventAudienceDnaUseCase getAudience;
    @MockitoBean private ImageUrlResolverPort images;

    @Test
    void elPropio_200ConLasSeisNotasO204() throws Exception {
        when(getMine.execute(FAN_ID)).thenReturn(Optional.of(DNA), Optional.empty());
        mvc.perform(get(MINE).with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(FAN.toString()))
                .andExpect(jsonPath("$.autenticidad.score").value(10.0))
                .andExpect(jsonPath("$.autenticidad.label").value("Irrefutable"))
                .andExpect(jsonPath("$.dataSufficiency").value("EMERGING"))
                .andExpect(jsonPath("$.calculatedAt").value(DNA.calculatedAt().toString()));
        mvc.perform(get(MINE).with(fan(FAN))).andExpect(status().isNoContent());
    }

    @Test
    void elDeOtraPersona_404SiNoLoTieneY400SiElIdNoEsValido() throws Exception {
        when(getOther.execute(eq(FAN_ID), any())).thenThrow(new MusicDnaNotFoundException(FAN_ID));
        mvc.perform(get("/api/v1/users/" + FAN + "/music-dna").with(fan(UUID.randomUUID()))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MUSIC_DNA_NOT_FOUND"));
        mvc.perform(get("/api/v1/users/no-es-un-id/music-dna").with(fan(FAN))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void elHistoricoPide12SiNoSeDiceNada() throws Exception {
        when(getHistory.execute(FAN_ID, 12)).thenReturn(List.of(DNA));
        mvc.perform(get(MINE + "/history").with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].summaryPhrase").value(DNA.summaryPhrase()));
    }

    @Test
    void generarLaCarta() throws Exception {
        when(images.resolveOrDefault(CARD.imageAssetId())).thenReturn("https://img/1");
        when(generate.execute(FAN_ID)).thenReturn(CARD).thenThrow(new MusicDnaNotShareableException());
        mvc.perform(post(MINE + "/card").with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").value("https://img/1"))
                .andExpect(jsonPath("$.shareUrl", endsWith("/adn-musical/" + CARD.shareToken())));
        mvc.perform(post(MINE + "/card").with(fan(FAN))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MUSIC_DNA_NOT_SHAREABLE"));
    }

    @Test
    void laCartaCompartidaSeVeSinSesion() throws Exception {
        when(getShared.execute(CARD.shareToken())).thenReturn(CARD);
        mvc.perform(get(CARD_URL)).andExpect(status().isOk()).andExpect(jsonPath("$.summaryPhrase").value(DNA.summaryPhrase()))
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(post(CARD_URL + "/shares").contentType("application/json").content("{\"channel\": \"whatsapp\"}")).andExpect(status().isAccepted());
        verify(recordShare).execute(CARD.shareToken(), ShareChannel.WHATSAPP);
        for (String body : List.of("{}", "{\"channel\": \"otro\"}")) {
            mvc.perform(post(CARD_URL + "/shares").contentType("application/json").content(body)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED")).andExpect(jsonPath("$.errors[0].field").value("channel"));
        }
    }

    @Test
    void elPublicoDeUnConcierto_soloParaPromotoras() throws Exception {
        UUID event = UUID.randomUUID();
        String url = "/api/v1/events/" + event + "/music-dna-insights";
        when(getAudience.execute(event, FAN)).thenReturn(AudienceDnaInsight.of(List.of(DNA), 1));
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
        mvc.perform(get(url).with(fan(FAN))).andExpect(status().isForbidden());
        mvc.perform(get(url).with(promoter(FAN))).andExpect(status().isOk()).andExpect(jsonPath("$.sufficientData").value(true))
                .andExpect(jsonPath("$.averageScores.AUTENTICIDAD").value(10.0));
    }

    @Test
    void sinSesion_401() throws Exception {
        for (String url : List.of(MINE, MINE + "/history", "/api/v1/users/" + FAN + "/music-dna")) {
            mvc.perform(get(url)).andExpect(status().isUnauthorized());
        }
        mvc.perform(post(MINE + "/card")).andExpect(status().isUnauthorized());
    }
}
