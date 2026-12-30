package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;
import com.gresk.modules.discovery.application.dto.RegisteredDiscovery;
import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.application.port.in.collection.ListMyDiscoveriesUseCase;
import com.gresk.modules.discovery.application.port.in.collection.RegisterDiscoveryUseCase;
import com.gresk.modules.discovery.application.port.in.collection.RemoveDiscoverySourceUseCase;
import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandHeatmapUseCase;
import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandSummaryUseCase;
import com.gresk.modules.discovery.application.port.in.demand.GetMyDemandUseCase;
import com.gresk.modules.discovery.application.port.in.demand.RaiseDemandSignalUseCase;
import com.gresk.modules.discovery.application.port.in.demand.WithdrawDemandSignalUseCase;
import com.gresk.modules.discovery.application.port.in.nearby.SearchNearbyArtistsUseCase;
import com.gresk.modules.discovery.application.port.in.search.GetArtistDiscoveryDetailUseCase;
import com.gresk.modules.discovery.application.port.in.search.SearchDiscoveryArtistsUseCase;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.discovery.domain.exception.DemandVoteRateLimitExceededException;
import com.gresk.modules.discovery.domain.exception.FanCityRequiredException;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.model.collection.EarlyStamp;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.demand.DemandSource;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.modules.discovery.domain.model.search.DiscoverySortOption;
import com.gresk.modules.discovery.infrastructure.web.mapper.DemandWebMapper;
import com.gresk.modules.discovery.infrastructure.web.mapper.DiscoveryWebMapper;
import com.gresk.modules.discovery.infrastructure.web.mapper.NearbyWebMapper;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({DiscoveryController.class, NearbyArtistsController.class, DemandVoteController.class, UserDiscoveryController.class,
        DiscoveryWebMapper.class, NearbyWebMapper.class, DemandWebMapper.class, SecurityContextService.class})
class DiscoveryControllersTest {

    private static final UUID FAN = UUID.randomUUID();
    private static final ArtistId ARTIST = ArtistId.generate();
    private static final String ARTISTS = "/api/v1/discovery/artists";
    private static final String NEARBY = "/api/v1/discovery/proximity/nearby";
    private static final String BRING_THEM = "/api/v1/discovery/bring-them/artists/" + ARTIST;
    private static final String DISCOVERIES = "/api/v1/users/me/discoveries";

    @Autowired private MockMvc mvc;
    @MockitoBean private SearchDiscoveryArtistsUseCase searchArtists;
    @MockitoBean private GetArtistDiscoveryDetailUseCase getDetail;
    @MockitoBean private SearchNearbyArtistsUseCase searchNearby;
    @MockitoBean private RaiseDemandSignalUseCase raise;
    @MockitoBean private WithdrawDemandSignalUseCase withdraw;
    @MockitoBean private GetArtistDemandHeatmapUseCase heatmap;
    @MockitoBean private GetArtistDemandSummaryUseCase summary;
    @MockitoBean private GetMyDemandUseCase myDemand;
    @MockitoBean private RegisterDiscoveryUseCase register;
    @MockitoBean private RemoveDiscoverySourceUseCase removeSource;
    @MockitoBean private ListMyDiscoveriesUseCase listDiscoveries;

    @ParameterizedTest
    @ValueSource(strings = {ARTISTS, NEARBY + "?lat=1&lng=1", DISCOVERIES})
    void sinSesion_401(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
        mvc.perform(post(BRING_THEM + "/votes")).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @CsvSource({ARTISTS + "?sort=OTRO,sort", ARTISTS + "?genres=OTRO,genres", ARTISTS + "?sizeTiers=OTRO,sizeTiers",
            ARTISTS + "?liveFilter=OTRO,liveFilter", ARTISTS + "/no-es-un-id,artistId", NEARBY + "?lat=1&lng=1&dateRange=OTRO,dateRange"})
    void unParametroQueNoExiste_400YDiceCual(String url, String parameter) throws Exception {
        mvc.perform(get(url).with(fan(FAN))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER")).andExpect(jsonPath("$.errors[0].field").value(parameter));
    }

    @ParameterizedTest
    @ValueSource(strings = {NEARBY + "?lat=91&lng=1", NEARBY + "?lat=1&lng=181", NEARBY + "?lat=1&lng=1&radiusMeters=199",
            NEARBY + "?lat=1&lng=1&radiusMeters=10001", NEARBY + "?lat=1&lng=1&maxPriceEur=-1",
            NEARBY + "?lat=1&lng=1&genres=INDIE,", ARTISTS + "?genres=INDIE,", ARTISTS + "?sizeTiers=,"})
    void unValorFueraDeRango_400(String url) throws Exception {
        mvc.perform(get(url).with(fan(FAN))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mvc.perform(get(BRING_THEM + "/heatmap?windowDays=0").with(fan(FAN))).andExpect(status().isBadRequest());
    }

    @Test
    void buscarTraduceLosFiltrosYRecortaLaPagina() throws Exception {
        when(searchArtists.execute(any())).thenAnswer(call -> new PageResult<>(List.of(),
                call.getArgument(0, DiscoveryFilters.class).page(), 0));
        mvc.perform(get(ARTISTS + "?genres=INDIE,ROCK&size=5000&onlyWithReviews=true").with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
        verify(searchArtists).execute(argThat(filters -> filters.genres().equals(Set.of(MusicGenre.INDIE, MusicGenre.ROCK))
                && filters.onlyWithReviews() && filters.sort() == DiscoverySortOption.GRESK_SCORE));
    }

    @Test
    void votarSinCuerpoOConOrigen() throws Exception {
        UserId fan = UserId.of(FAN);
        when(raise.execute(any())).thenReturn(new RaiseDemandSignalResult(3, 2, "Girona"));
        mvc.perform(post(BRING_THEM + "/votes").with(fan(FAN))).andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true)).andExpect(jsonPath("$.totalActive").value(3))
                .andExpect(jsonPath("$.myCityActiveCount").value(2)).andExpect(jsonPath("$.cityDisplayName").value("Girona"));
        verify(raise).execute(new RaiseDemandSignalCommand(ARTIST, fan, DemandSource.ARTIST_PROFILE));
        mvc.perform(post(BRING_THEM + "/votes").with(fan(FAN)).contentType("application/json").content("{\"source\": \"OTRO\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete(BRING_THEM + "/votes").with(fan(FAN))).andExpect(status().isNoContent());
        verify(withdraw).execute(new WithdrawDemandSignalCommand(ARTIST, fan));
    }

    @Test
    void losErroresDeVotarTienenSuCodigo() throws Exception {
        when(raise.execute(any())).thenThrow(new ArtistNotFoundException(ARTIST), new FanCityRequiredException(),
                new DemandVoteRateLimitExceededException(10));
        for (int code : new int[] {404, 422, 429}) {
            mvc.perform(post(BRING_THEM + "/votes").with(fan(FAN))).andExpect(status().is(code));
        }
    }

    @Test
    void apuntarUnDescubrimiento_201SiEsNuevoY200SiYaEstaba() throws Exception {
        UserDiscoveryView view = new UserDiscoveryView(UserArtistDiscovery.discover(UserId.of(FAN), ARTIST, SizeTier.MICRO,
                DiscoverySource.SAVE), "Mourn", SizeTier.MICRO, EarlyStamp.NONE);
        when(register.execute(UserId.of(FAN), ARTIST, DiscoverySource.SAVE))
                .thenReturn(new RegisteredDiscovery(view, true), new RegisteredDiscovery(view, false));
        String body = "{\"artistId\": \"" + ARTIST + "\", \"source\": \"SAVE\"}";
        mvc.perform(post(DISCOVERIES).with(fan(FAN)).contentType("application/json").content(body)).andExpect(status().isCreated())
                .andExpect(header().string("Location", DISCOVERIES)).andExpect(jsonPath("$.levelAtDiscovery").value(3));
        mvc.perform(post(DISCOVERIES).with(fan(FAN)).contentType("application/json").content(body)).andExpect(status().isOk());
        mvc.perform(post(DISCOVERIES).with(fan(FAN)).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        mvc.perform(delete(DISCOVERIES + "/" + ARTIST + "/sources/SAVE").with(fan(FAN))).andExpect(status().isNoContent());
        verify(removeSource).execute(UserId.of(FAN), ARTIST, DiscoverySource.SAVE);
    }
}
