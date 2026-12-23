package com.gresk.modules.tastemaker.infrastructure.web;

import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.application.port.in.CreateRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.FollowTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetMyTastemakerProfileUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetTastemakerFeedUseCase;
import com.gresk.modules.tastemaker.application.port.in.GetTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.InviteTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListFollowedTastemakersUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListOwnRecommendationsUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListPublishedRecommendationsUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListTastemakerFollowersUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListTastemakersUseCase;
import com.gresk.modules.tastemaker.application.port.in.PublishRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.RetractRecommendationUseCase;
import com.gresk.modules.tastemaker.application.port.in.RevokeTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.UnfollowTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.exception.RecommendationNotFoundException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import com.gresk.modules.tastemaker.infrastructure.web.mapper.TastemakerWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.fan;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({TastemakerController.class, RecommendationController.class, TastemakerWebMapper.class, SecurityContextService.class})
class TastemakerControllerTest {

    private static final UUID ME = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final String TASTEMAKERS = "/api/v1/tastemakers";
    private static final String RECOMMENDATIONS = TASTEMAKERS + "/recommendations";
    private static final TastemakerProfile CREATOR = TastemakerProfile.invite(AccountId.of(ME), TastemakerType.JOURNALIST, "Radio Uno", null);
    private static final UUID ID = CREATOR.getId().value();
    private static final UUID EVENT = UUID.randomUUID();
    private static final Recommendation RECOMMENDATION = Recommendation.draft(CREATOR.getId(), RecommendationTargetType.EVENT, EVENT, "Id",
            new SponsorshipInfo(true, "Cervezas Alba"));
    private static final UUID RECOMMENDED = RECOMMENDATION.getId().value();

    @Autowired private MockMvc mvc;
    @MockitoBean private InviteTastemakerUseCase inviteTastemaker;
    @MockitoBean private RevokeTastemakerUseCase revokeTastemaker;
    @MockitoBean private ListTastemakersUseCase listTastemakers;
    @MockitoBean private GetTastemakerUseCase getTastemaker;
    @MockitoBean private GetMyTastemakerProfileUseCase getMine;
    @MockitoBean private FollowTastemakerUseCase followTastemaker;
    @MockitoBean private UnfollowTastemakerUseCase unfollowTastemaker;
    @MockitoBean private ListTastemakerFollowersUseCase listFollowers;
    @MockitoBean private ListFollowedTastemakersUseCase listFollowed;
    @MockitoBean private CreateRecommendationUseCase createRecommendation;
    @MockitoBean private PublishRecommendationUseCase publishRecommendation;
    @MockitoBean private RetractRecommendationUseCase retractRecommendation;
    @MockitoBean private GetRecommendationUseCase getRecommendation;
    @MockitoBean private ListPublishedRecommendationsUseCase listPublished;
    @MockitoBean private ListOwnRecommendationsUseCase listOwn;
    @MockitoBean private GetTastemakerFeedUseCase getFeed;

    @Test
    void sinSesionNoSeEntraYSoloUnAdministradorGestionaCreadores() throws Exception {
        mvc.perform(get(TASTEMAKERS + "/" + ID)).andExpect(status().isUnauthorized());
        mvc.perform(get(TASTEMAKERS).with(fan(ME))).andExpect(status().isForbidden());
        mvc.perform(post(TASTEMAKERS + "/" + ID + "/revoke").with(fan(ME))).andExpect(status().isForbidden());
        mvc.perform(post(TASTEMAKERS).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content(invitation("JOURNALIST")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(inviteTastemaker, revokeTastemaker, listTastemakers);
    }

    @Test
    void invitar_devuelve201ConSuDireccion() throws Exception {
        when(inviteTastemaker.execute(new InviteTastemakerCommand(ME, TastemakerType.JOURNALIST, "Radio Uno", null))).thenReturn(CREATOR);

        mvc.perform(post(TASTEMAKERS).with(admin()).contentType(MediaType.APPLICATION_JSON).content(invitation("JOURNALIST")))
                .andExpect(status().isCreated()).andExpect(header().string("Location", TASTEMAKERS + "/" + ID))
                .andExpect(jsonPath("$.accountId").value(ME.toString())).andExpect(jsonPath("$.status").value("VERIFIED"));
        mvc.perform(post(TASTEMAKERS).with(admin()).contentType(MediaType.APPLICATION_JSON).content(invitation("INFLUENCER")))
                .andExpect(status().isBadRequest());
        mvc.perform(post(TASTEMAKERS + "/" + ID + "/revoke").with(admin())).andExpect(status().isNoContent());
    }

    @Test
    void perfilesYSeguidores() throws Exception {
        when(getTastemaker.execute(ID)).thenReturn(CREATOR);
        when(getMine.execute(ME)).thenThrow(new TastemakerNotFoundException());
        when(listTastemakers.execute(TastemakerStatus.VERIFIED, PAGE)).thenReturn(new PageResult<>(List.of(CREATOR), PAGE, 1));
        when(listFollowers.execute(ID, PAGE)).thenReturn(new PageResult<>(List.of(UserId.of(ME)), PAGE, 1));
        when(listFollowed.execute(ME, PAGE)).thenReturn(new PageResult<>(List.of(CREATOR.getId()), PAGE, 1));

        mvc.perform(get(TASTEMAKERS + "/" + ID).with(fan(ME))).andExpect(status().isOk()).andExpect(jsonPath("$.displayName").value("Radio Uno"));
        mvc.perform(get("/api/v1/users/me/tastemaker-profile").with(fan(ME))).andExpect(status().isNotFound());
        mvc.perform(get(TASTEMAKERS).with(admin())).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.content[0].id").value(ID.toString()));
        mvc.perform(get(TASTEMAKERS).param("status", "OTRO").with(admin())).andExpect(status().isBadRequest());
        mvc.perform(get(TASTEMAKERS + "/" + ID + "/followers").with(fan(ME))).andExpect(jsonPath("$.content[0]").value(ME.toString()));
        mvc.perform(get("/api/v1/users/me/followed-tastemakers").with(fan(ME))).andExpect(jsonPath("$.content[0]").value(ID.toString()));
        mvc.perform(post(TASTEMAKERS + "/" + ID + "/follow").with(fan(ME))).andExpect(status().isNoContent());
        mvc.perform(delete(TASTEMAKERS + "/" + ID + "/follow").with(fan(ME))).andExpect(status().isNoContent());
        verify(followTastemaker).execute(ID, ME);
        verify(unfollowTastemaker).execute(ID, ME);
    }

    @Test
    void recomendar_devuelve201ConSuDireccion() throws Exception {
        when(createRecommendation.execute(new CreateRecommendationCommand(ME, RecommendationTargetType.EVENT, EVENT, "Id", true, "Cervezas Alba")))
                .thenReturn(RECOMMENDATION);

        mvc.perform(post(RECOMMENDATIONS).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{\"targetType\": \"EVENT\", \"targetId\": \""
                        + EVENT + "\", \"note\": \"Id\", \"sponsored\": true, \"sponsorName\": \"Cervezas Alba\"}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", RECOMMENDATIONS + "/" + RECOMMENDED))
                .andExpect(jsonPath("$.status").value("DRAFT")).andExpect(jsonPath("$.sponsorName").value("Cervezas Alba"));
        mvc.perform(post(RECOMMENDATIONS).with(fan(ME)).contentType(MediaType.APPLICATION_JSON).content("{\"targetType\": \"EVENT\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publicarRetirarYLeer() throws Exception {
        when(publishRecommendation.execute(RECOMMENDED, ME)).thenReturn(RECOMMENDATION);
        when(retractRecommendation.execute(RECOMMENDED, ME)).thenReturn(RECOMMENDATION);
        when(getRecommendation.execute(RECOMMENDED, ME)).thenThrow(new RecommendationNotFoundException());
        PageResult<Recommendation> page = new PageResult<>(List.of(RECOMMENDATION), PAGE, 1);
        when(listPublished.execute(ID, PAGE)).thenReturn(page);
        when(listOwn.execute(ID, ME, PAGE)).thenReturn(page);
        when(getFeed.execute(ME, PAGE)).thenReturn(page);

        mvc.perform(post(RECOMMENDATIONS + "/" + RECOMMENDED + "/publish").with(fan(ME))).andExpect(status().isOk());
        mvc.perform(post(RECOMMENDATIONS + "/" + RECOMMENDED + "/retract").with(fan(ME))).andExpect(status().isOk());
        mvc.perform(get(RECOMMENDATIONS + "/" + RECOMMENDED).with(fan(ME))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECOMMENDATION_NOT_FOUND"));
        for (String path : List.of(TASTEMAKERS + "/" + ID + "/recommendations", TASTEMAKERS + "/" + ID + "/recommendations/manage",
                "/api/v1/users/me/tastemaker-feed")) {
            mvc.perform(get(path).with(fan(ME))).andExpect(jsonPath("$.total").value(1))
                    .andExpect(jsonPath("$.content[0].targetId").value(EVENT.toString()));
        }
    }

    private static String invitation(String type) {
        return "{\"accountId\": \"" + ME + "\", \"type\": \"" + type + "\", \"displayName\": \"Radio Uno\"}";
    }
}
