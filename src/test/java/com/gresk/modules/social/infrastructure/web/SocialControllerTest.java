package com.gresk.modules.social.infrastructure.web;

import com.gresk.modules.social.application.dto.FollowOutcome;
import com.gresk.modules.social.application.dto.FollowRequestDetails;
import com.gresk.modules.social.application.dto.FollowStats;
import com.gresk.modules.social.application.dto.FoundUser;
import com.gresk.modules.social.application.port.in.AcceptFollowRequestUseCase;
import com.gresk.modules.social.application.port.in.GetAccountPrivacyUseCase;
import com.gresk.modules.social.application.port.in.GetFollowStatsUseCase;
import com.gresk.modules.social.application.port.in.ListFollowRequestsUseCase;
import com.gresk.modules.social.application.port.in.ListFollowersUseCase;
import com.gresk.modules.social.application.port.in.ListFollowingUseCase;
import com.gresk.modules.social.application.port.in.RejectFollowRequestUseCase;
import com.gresk.modules.social.application.port.in.RequestFollowUseCase;
import com.gresk.modules.social.application.port.in.SearchUsersUseCase;
import com.gresk.modules.social.application.port.in.SetAccountPrivacyUseCase;
import com.gresk.modules.social.application.port.in.UnfollowUserUseCase;
import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.modules.social.domain.exception.PrivateAccountException;
import com.gresk.modules.social.infrastructure.web.mapper.SocialWebMapper;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({SocialController.class, SocialWebMapper.class, SecurityContextService.class})
class SocialControllerTest {

    private static final UUID ME = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final UserView LAURA = new UserView(UUID.randomUUID(), "Laura", "Madrid", "avatar", Set.of(), Instant.EPOCH);
    private static final String USERS = "/api/v1/users/";

    @Autowired private MockMvc mvc;
    @MockitoBean private SearchUsersUseCase searchUsers;
    @MockitoBean private RequestFollowUseCase requestFollow;
    @MockitoBean private UnfollowUserUseCase unfollowUser;
    @MockitoBean private AcceptFollowRequestUseCase acceptRequest;
    @MockitoBean private RejectFollowRequestUseCase rejectRequest;
    @MockitoBean private ListFollowRequestsUseCase listRequests;
    @MockitoBean private ListFollowersUseCase listFollowers;
    @MockitoBean private ListFollowingUseCase listFollowing;
    @MockitoBean private GetFollowStatsUseCase getStats;
    @MockitoBean private GetAccountPrivacyUseCase getPrivacy;
    @MockitoBean private SetAccountPrivacyUseCase setPrivacy;
    @MockitoBean private ImageUrlResolverPort images;

    @BeforeEach
    void avatar() {
        when(images.resolveOrDefault(any())).thenReturn("https://fotos.test/laura.jpg");
    }

    @Test
    void sinSesionNoSeVeNada() throws Exception {
        mvc.perform(get(USERS + LAURA.id() + "/followers")).andExpect(status().isUnauthorized());
        mvc.perform(post(USERS + LAURA.id() + "/follow")).andExpect(status().isUnauthorized());
    }

    @Test
    void buscar_devuelveLaRelacionConCadaPersona() throws Exception {
        when(searchUsers.execute(ME, "lau", PageQuery.of(0, 100))).thenReturn(List.of(new FoundUser(LAURA, true, false, true)));

        mvc.perform(get(USERS + "search").param("q", "lau").param("size", "500").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].user.name").value("Laura"))
                .andExpect(jsonPath("$[0].user.avatarUrl").value("https://fotos.test/laura.jpg"))
                .andExpect(jsonPath("$[0].isPrivate").value(true))
                .andExpect(jsonPath("$[0].viewerHasPendingRequest").value(true));
        mvc.perform(get(USERS + "search").with(fan(ME))).andExpect(status().isBadRequest());
    }

    @Test
    void seguir_diceComoHaQuedado() throws Exception {
        when(requestFollow.execute(ME, LAURA.id())).thenReturn(FollowOutcome.REQUEST_PENDING);
        when(requestFollow.execute(ME, ME)).thenThrow(new CannotFollowSelfException());

        mvc.perform(post(USERS + LAURA.id() + "/follow").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REQUEST_PENDING"));
        mvc.perform(post(USERS + ME + "/follow").with(fan(ME))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CANNOT_FOLLOW_SELF"));
        mvc.perform(post(USERS + "no-es-un-id/follow").with(fan(ME))).andExpect(status().isBadRequest());
    }

    @Test
    void dejarDeSeguir_devuelve204() throws Exception {
        mvc.perform(delete(USERS + LAURA.id() + "/follow").with(fan(ME))).andExpect(status().isNoContent());
        verify(unfollowUser).execute(ME, LAURA.id());
    }

    @Test
    void listas_vanPaginadasYUnaCuentaPrivadaResponde403() throws Exception {
        PageResult<UserView> page = new PageResult<>(List.of(LAURA), PAGE, 31);
        when(listFollowers.followersOf(LAURA.id(), ME, PAGE)).thenReturn(page);
        when(listFollowing.followedBy(LAURA.id(), ME, PAGE)).thenReturn(page).thenThrow(new PrivateAccountException());

        mvc.perform(get(USERS + LAURA.id() + "/followers").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].city").value("Madrid")).andExpect(jsonPath("$.total").value(31));
        mvc.perform(get(USERS + LAURA.id() + "/following").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Laura"));
        mvc.perform(get(USERS + LAURA.id() + "/following").with(fan(ME))).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PRIVATE_ACCOUNT"));
    }

    @Test
    void contadores() throws Exception {
        when(getStats.execute(ME, LAURA.id())).thenReturn(new FollowStats(3, 2, true, false, true));

        mvc.perform(get(USERS + LAURA.id() + "/follow-stats").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.followersCount").value(3)).andExpect(jsonPath("$.followingCount").value(2))
                .andExpect(jsonPath("$.viewerIsFollowing").value(true)).andExpect(jsonPath("$.targetFollowsViewer").value(true));
    }

    @Test
    void solicitudes_seListanYSeContestan() throws Exception {
        when(listRequests.execute(ME, PAGE)).thenReturn(
                new PageResult<>(List.of(new FollowRequestDetails(LAURA, Instant.parse("2026-12-01T10:00:00Z"))), PAGE, 1));
        doThrow(new FollowRequestNotFoundException()).when(rejectRequest).reject(ME, LAURA.id());

        mvc.perform(get(USERS + "me/follow-requests").with(fan(ME))).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].requester.name").value("Laura"))
                .andExpect(jsonPath("$.content[0].requestedAt").value("2026-12-01T10:00:00Z"));
        mvc.perform(post(USERS + LAURA.id() + "/follow-requests/accept").with(fan(ME))).andExpect(status().isNoContent());
        verify(acceptRequest).accept(ME, LAURA.id());
        mvc.perform(post(USERS + LAURA.id() + "/follow-requests/reject").with(fan(ME))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FOLLOW_REQUEST_NOT_FOUND"));
    }

    @Test
    void privacidad_seVeLaMia() throws Exception {
        when(getPrivacy.isPrivate(ME)).thenReturn(true);
        mvc.perform(get(USERS + "me/privacy").with(fan(ME)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isPrivate").value(true));
        mvc.perform(get(USERS + "me/privacy")).andExpect(status().isUnauthorized());
    }

    @Test
    void privacidad_hayQueDecirSiONo() throws Exception {
        mvc.perform(put(USERS + "me/privacy").with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{\"isPrivate\": true}"))
                .andExpect(status().isNoContent());
        verify(setPrivacy).execute(ME, true);
        mvc.perform(put(USERS + "me/privacy").with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
