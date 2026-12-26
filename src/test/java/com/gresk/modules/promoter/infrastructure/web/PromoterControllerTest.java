package com.gresk.modules.promoter.infrastructure.web;

import com.gresk.modules.promoter.application.command.UpdatePromoterProfileCommand;
import com.gresk.modules.promoter.application.port.in.GetBringThemBoardUseCase;
import com.gresk.modules.promoter.application.port.in.GetDemandMilestonesUseCase;
import com.gresk.modules.promoter.application.port.in.GetPromoterDashboardUseCase;
import com.gresk.modules.promoter.application.port.in.GetPromoterEventsUseCase;
import com.gresk.modules.promoter.application.port.in.GetPromoterProfileUseCase;
import com.gresk.modules.promoter.application.port.in.GetRecentArtistsUseCase;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterLogoUseCase;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterProfileUseCase;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import com.gresk.modules.promoter.domain.exception.PromoterNotActiveException;
import com.gresk.modules.promoter.domain.exception.PromoterNotFoundException;
import com.gresk.modules.promoter.domain.model.CityDemandLead;
import com.gresk.modules.promoter.domain.model.PromoterEvent;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({PromoterController.class, SecurityContextService.class})
class PromoterControllerTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final String ME = "/api/v1/promoters/me";

    @Autowired private MockMvc mvc;
    @MockitoBean private GetPromoterProfileUseCase getProfile;
    @MockitoBean private GetPromoterDashboardUseCase getDashboard;
    @MockitoBean private GetPromoterEventsUseCase getEvents;
    @MockitoBean private GetRecentArtistsUseCase getRecentArtists;
    @MockitoBean private GetBringThemBoardUseCase getBringThemBoard;
    @MockitoBean private GetDemandMilestonesUseCase getDemandMilestones;
    @MockitoBean private UpdatePromoterProfileUseCase updateProfile;
    @MockitoBean private UpdatePromoterLogoUseCase updateLogo;

    @Test
    void unConciertoLlevaElPrecioDeAhoraYElOriginal() throws Exception {
        UUID event = UUID.randomUUID();
        Instant date = Instant.parse("2027-01-15T20:00:00Z");
        when(getEvents.execute(PROMOTER)).thenReturn(List.of(new PromoterEvent(event, null, "Concierto", date, "Sala", "Girona",
                "PUBLISHED", 200, 50, new BigDecimal("900"), new BigDecimal("20"), new BigDecimal("12"), "JAZZ, ROCK", "img", 4.5,
                new PromoterEvent.FlashDeal(true, true, new BigDecimal("12"), 24, 40, 6, date))));

        mvc.perform(get(ME + "/events").with(promoter(PROMOTER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(event.toString()))
                .andExpect(jsonPath("$[0].showId").value(nullValue()))
                .andExpect(jsonPath("$[0].eventDate").value("2027-01-15T20:00:00Z"))
                .andExpect(jsonPath("$[0].price").value(12))
                .andExpect(jsonPath("$[0].basePrice").value(20))
                .andExpect(jsonPath("$[0].conversionRate").value(25.0))
                .andExpect(jsonPath("$[0].genre").value("JAZZ, ROCK"))
                .andExpect(jsonPath("$[0].flashDealEnabled").value(true))
                .andExpect(jsonPath("$[0].flashDealEndsAt").value("2027-01-15T20:00:00Z"));
    }

    @Test
    void laDemandaPideVeinteConUnVotoSiNoSeIndicaNada() throws Exception {
        when(getBringThemBoard.execute(new BringThemBoardQuery(PROMOTER, null, 1, 20)))
                .thenReturn(List.of(new CityDemandLead(UUID.randomUUID(), "Grupo", "img", "girona", "Girona", 4, 1)));

        mvc.perform(get(ME + "/bring-them/demand").with(promoter(PROMOTER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].verifiedAttendeeShare").value(0.25));
    }

    @Test
    void editarValidaLosCampos() throws Exception {
        mvc.perform(put(ME).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Sala\",\"city\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors", hasSize(3)));
        verifyNoInteractions(updateProfile);

        mvc.perform(put(ME).with(promoter(PROMOTER)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Sala\",\"city\":\"Girona\",\"country\":\"España\",\"address\":\"Plaça 2\"}"))
                .andExpect(status().isNoContent());
        verify(updateProfile).execute(PROMOTER, new UpdatePromoterProfileCommand("Sala", "Plaça 2", "Girona", "España", null, null));
    }

    @Test
    void losErroresDelCasoDeUsoLleganConSuCodigo() throws Exception {
        when(getProfile.execute(PROMOTER)).thenThrow(new PromoterNotActiveException(PROMOTER));
        when(getDashboard.execute(PROMOTER)).thenThrow(new PromoterNotFoundException(PromoterId.of(PROMOTER)));

        mvc.perform(get(ME).with(promoter(PROMOTER))).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("PROMOTER_NOT_ACTIVE"));
        mvc.perform(get(ME + "/dashboard").with(promoter(PROMOTER))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PROMOTER_NOT_FOUND"));
    }

    @Test
    void unFanNoEntra() throws Exception {
        for (String path : List.of("", "/dashboard", "/events", "/artists/recent", "/bring-them/demand", "/bring-them/milestones")) {
            mvc.perform(get(ME + path).with(fan(PROMOTER))).andExpect(status().isForbidden());
        }
        verifyNoInteractions(getProfile, getDashboard, getEvents, getRecentArtists, getBringThemBoard, getDemandMilestones);
    }
}
