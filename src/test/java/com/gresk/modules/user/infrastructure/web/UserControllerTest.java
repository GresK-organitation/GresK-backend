package com.gresk.modules.user.infrastructure.web;

import com.gresk.modules.user.application.command.UpdateUserProfileCommand;
import com.gresk.modules.user.application.dto.UserDashboard;
import com.gresk.modules.user.application.port.in.GetUserDashboardUseCase;
import com.gresk.modules.user.application.port.in.UpdateUserAvatarUseCase;
import com.gresk.modules.user.application.port.in.UpdateUserProfileUseCase;
import com.gresk.modules.user.domain.model.EventRecommendation;
import com.gresk.modules.user.domain.model.UserTier;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.image;
import static com.gresk.support.Callers.json;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({UserController.class, SecurityContextService.class})
class UserControllerTest {

    private static final UUID USER = UUID.randomUUID();

    @Autowired private MockMvc mvc;
    @MockitoBean private UpdateUserProfileUseCase updateProfile;
    @MockitoBean private UpdateUserAvatarUseCase updateAvatar;
    @MockitoBean private GetUserDashboardUseCase getDashboard;

    @Test
    void laHoraDelConciertoEsLaDeMadridSeaCualSeaLaDelServidor() throws Exception {
        EventRecommendation event = new EventRecommendation(UUID.randomUUID(), "Fin de año", "Sala",
                Instant.parse("2026-12-31T23:30:00Z"), "img", "ROCK", new BigDecimal("18.50"));
        EventRecommendation free = new EventRecommendation(UUID.randomUUID(), "Gratis", "Sala",
                Instant.parse("2026-07-01T19:00:00Z"), "img", null, null);
        when(getDashboard.execute(USER)).thenReturn(
                new UserDashboard(USER, "Laura", "Siempre en primera fila", "Barcelona", UserTier.FREE, 10, "avatar", Set.of(), List.of(event, free), List.of()));

        mvc.perform(get("/api/v1/users/me/dashboard").with(fan(USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Barcelona"))
                .andExpect(jsonPath("$.description").value("Siempre en primera fila"))
                .andExpect(jsonPath("$.events[0].date").value("2027-01-01"))
                .andExpect(jsonPath("$.events[0].time").value("00:30"))
                .andExpect(jsonPath("$.events[0].price").value("18.5"))
                .andExpect(jsonPath("$.events[1].time").value("21:00"))
                .andExpect(jsonPath("$.events[1].price").value("0"))
                .andExpect(jsonPath("$.events[1].category").value("General"));
    }

    @Test
    void editarValidaLosCamposYSoloTocaElPerfilPropio() throws Exception {
        mvc.perform(put("/api/v1/users/me").with(fan(USER)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"city\":\"Girona\",\"musicGenres\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors", hasSize(2)));
        verifyNoInteractions(updateProfile);

        mvc.perform(put("/api/v1/users/me").with(fan(USER)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Laura\",\"city\":\"Girona\",\"musicGenres\":[\"JAZZ\"]}"))
                .andExpect(status().isNoContent());
        verify(updateProfile).execute(USER, new UpdateUserProfileCommand("Laura", null, "Girona", Set.of("JAZZ")));
    }

    @Test
    void laFotoTieneQueSerUnaImagenYSoloLaCambiaUnFan() throws Exception {
        mvc.perform(multipart(HttpMethod.PATCH, "/api/v1/users/me/avatar").file(json("file", "{}")).with(fan(USER)))
                .andExpect(status().is4xxClientError());
        mvc.perform(multipart(HttpMethod.PATCH, "/api/v1/users/me/avatar").file(image("file")).with(promoter(USER)))
                .andExpect(status().isForbidden());
        verifyNoInteractions(updateAvatar);
    }
}
