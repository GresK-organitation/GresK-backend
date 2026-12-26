package com.gresk.modules.passport.infrastructure.web;

import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;
import com.gresk.modules.passport.application.command.RevokeStampCommand;
import com.gresk.modules.passport.application.dto.EarlyAccessDetails;
import com.gresk.modules.passport.application.dto.PassportDetails;
import com.gresk.modules.passport.application.port.in.ConfigureEarlyAccessUseCase;
import com.gresk.modules.passport.application.port.in.GetEarlyAccessUseCase;
import com.gresk.modules.passport.application.port.in.GetPassportUseCase;
import com.gresk.modules.passport.application.port.in.RedeemEarlyAccessUseCase;
import com.gresk.modules.passport.application.port.in.RevokeStampUseCase;
import com.gresk.modules.passport.domain.exception.EarlyAccessQuotaExceededException;
import com.gresk.modules.passport.domain.model.BadgeType;
import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.LoyaltyLevel;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.StampArtwork;
import com.gresk.modules.passport.infrastructure.web.mapper.PassportWebMapper;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({PassportController.class, EarlyAccessController.class, PassportWebMapper.class, SecurityContextService.class})
class PassportControllerTest {

    private static final UUID ME = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID STAMP = UUID.randomUUID();
    private static final String REVOKE = "/api/v1/passport/stamps/" + STAMP + "/revoke";
    private static final String EARLY_ACCESS = "/api/v1/events/" + EVENT + "/early-access";
    private static final String CONFIG = "{\"enabled\": true, \"minLevel\": \"GOLD\", \"quota\": 20}";

    @Autowired private MockMvc mvc;
    @MockitoBean private GetPassportUseCase getPassport;
    @MockitoBean private RevokeStampUseCase revokeStamp;
    @MockitoBean private GetEarlyAccessUseCase getEarlyAccess;
    @MockitoBean private ConfigureEarlyAccessUseCase configure;
    @MockitoBean private RedeemEarlyAccessUseCase redeem;
    @MockitoBean private ImageUrlResolverPort images;

    @Test
    void miPasaporteTraeNivelSellosEInsignias() throws Exception {
        when(getPassport.execute(ME)).thenReturn(new PassportDetails(DigitalPassport.createFor(ME), List.of(stamp("cartel"), stamp(null)),
                List.of(CulturalBadge.award(ME, BadgeType.FIRST_CONCERT, "Primer sello"))));
        when(images.resolveOrDefault(AssetId.of("cartel"))).thenReturn("https://fotos.test/cartel.jpg");

        mvc.perform(get("/api/v1/users/me/passport").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.currentLevel").value("BRONZE"))
                .andExpect(jsonPath("$.stamps[0].eventTitle").value("Bolo"))
                .andExpect(jsonPath("$.stamps[0].posterUrl").value("https://fotos.test/cartel.jpg"))
                .andExpect(jsonPath("$.stamps[0].eventDate").value("2026-05-29T20:00:00Z"))
                .andExpect(jsonPath("$.stamps[1].posterUrl").isEmpty())
                .andExpect(jsonPath("$.badges[0].type").value("FIRST_CONCERT")).andExpect(jsonPath("$.badges[0].criteria").value("Primer sello"));
        mvc.perform(get("/api/v1/users/me/passport")).andExpect(status().isUnauthorized());
    }

    @Test
    void soloUnAdministradorRetiraSellos() throws Exception {
        String body = "{\"reasonCode\": \"FRAUD\", \"detail\": \"Duplicada\"}";
        mvc.perform(post(REVOKE).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post(REVOKE).with(admin()).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        mvc.perform(post(REVOKE).with(admin()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reasonCode\": \"" + "A".repeat(51) + "\"}")).andExpect(status().isBadRequest());
        verifyNoInteractions(revokeStamp);

        mvc.perform(post(REVOKE).with(admin()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isNoContent());
        verify(revokeStamp).execute(new RevokeStampCommand(STAMP, "FRAUD", "Duplicada"));
    }

    @Test
    void soloUnaPromotoraConfiguraElAccesoAnticipado() throws Exception {
        mvc.perform(put(EARLY_ACCESS).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content(CONFIG)).andExpect(status().isForbidden());
        for (String body : List.of("{\"minLevel\": \"GOLD\", \"quota\": 20}", "{\"enabled\": true, \"minLevel\": \"DIAMOND\", \"quota\": 20}",
                "{\"enabled\": true, \"minLevel\": \"GOLD\", \"quota\": -1}")) {
            mvc.perform(put(EARLY_ACCESS).with(promoter(ME)).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(configure);

        mvc.perform(put(EARLY_ACCESS).with(promoter(ME)).contentType(MediaType.APPLICATION_JSON).content(CONFIG)).andExpect(status().isNoContent());
        verify(configure).execute(new ConfigureEarlyAccessCommand(ME, EVENT, true, LoyaltyLevel.GOLD, 20));
    }

    @Test
    void elAccesoAnticipadoSeVeSinSesion() throws Exception {
        mvc.perform(get(EARLY_ACCESS)).andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.minLevel").isEmpty());

        when(getEarlyAccess.execute(EVENT, ME)).thenReturn(Optional.of(
                new EarlyAccessDetails(new EarlyAccessConfig(EVENT, true, LoyaltyLevel.GOLD, 20), 19, true)));
        mvc.perform(get(EARLY_ACCESS).with(fan(ME))).andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.minLevel").value("GOLD")).andExpect(jsonPath("$.quota").value(20))
                .andExpect(jsonPath("$.remaining").value(19)).andExpect(jsonPath("$.redeemed").value(true));
    }

    @Test
    void canjear() throws Exception {
        mvc.perform(post(EARLY_ACCESS + "/redeem")).andExpect(status().isUnauthorized());
        mvc.perform(post(EARLY_ACCESS + "/redeem").with(fan(ME))).andExpect(status().isNoContent());

        doThrow(new EarlyAccessQuotaExceededException()).when(redeem).execute(ME, EVENT);
        mvc.perform(post(EARLY_ACCESS + "/redeem").with(fan(ME))).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("EARLY_ACCESS_QUOTA_EXCEEDED"));
    }

    private static Stamp stamp(String poster) {
        return Stamp.issue(ME, UUID.randomUUID(), EVENT, null, 100,
                new StampArtwork(poster, "Bolo", "Sala", "Girona", Instant.parse("2026-05-29T20:00:00Z")));
    }
}
