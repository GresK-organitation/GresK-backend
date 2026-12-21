package com.gresk.shared.infrastructure.external;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.gresk.modules.tendencias.stats.infrastructure.config.TendenciasCacheConfig;
import com.gresk.shared.infrastructure.bandsintown.BandsintownApiClient;
import com.gresk.shared.infrastructure.bandsintown.BandsintownClient;
import com.gresk.shared.infrastructure.bandsintown.BandsintownConfig;
import com.gresk.shared.infrastructure.config.CacheConfig;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzApiClient;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzClient;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzConfig;
import com.gresk.shared.infrastructure.spotify.SpotifyApiClient;
import com.gresk.shared.infrastructure.spotify.SpotifyAuthClient;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyConfig;
import com.gresk.shared.infrastructure.spotify.SpotifyTokenService;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.ratelimiter.autoconfigure.RateLimiterAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.moreThanOrExactly;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Los clientes externos con la configuración real de {@code application.yml} (solo se acortan las
 * esperas), contra APIs simuladas con WireMock.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = ExternalClientsTest.Clients.class,
        properties = {
                "SPOTIFY_READ_TIMEOUT_MS=400", "BANDSINTOWN_READ_TIMEOUT_MS=400", "MUSICBRAINZ_READ_TIMEOUT_MS=400",
                "SPOTIFY_CLIENT_ID=id", "SPOTIFY_CLIENT_SECRET=secret", "BANDSINTOWN_APP_ID=app",
                "resilience4j.retry.configs.external.wait-duration=10ms",
                "resilience4j.retry.instances.musicbrainz.wait-duration=10ms",
                "resilience4j.ratelimiter.instances.musicbrainz.limit-refresh-period=20ms"})
class ExternalClientsTest {

    @Configuration
    @EnableFeignClients(clients = {SpotifyApiClient.class, SpotifyAuthClient.class,
            BandsintownApiClient.class, MusicBrainzApiClient.class})
    @ImportAutoConfiguration({FeignAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
            JacksonAutoConfiguration.class, AopAutoConfiguration.class, CircuitBreakerAutoConfiguration.class,
            RetryAutoConfiguration.class, RateLimiterAutoConfiguration.class})
    @Import({CacheConfig.class, TendenciasCacheConfig.class, SpotifyConfig.class, SpotifyTokenService.class,
            SpotifyClient.class, BandsintownConfig.class, BandsintownClient.class, MusicBrainzConfig.class,
            MusicBrainzClient.class})
    static class Clients {}

    private static final WireMockServer API = new WireMockServer(options().dynamicPort());

    @DynamicPropertySource
    static void urls(DynamicPropertyRegistry registry) {
        API.start();
        registry.add("spotify.auth-url", () -> API.baseUrl() + "/token");
        registry.add("spotify.api-url", API::baseUrl);
        registry.add("bandsintown.api-url", () -> API.baseUrl() + "/bit");
        registry.add("musicbrainz.api-url", () -> API.baseUrl() + "/mb");
    }

    @Autowired private SpotifyClient          spotify;
    @Autowired private SpotifyTokenService    tokens;
    @Autowired private BandsintownClient      bandsintown;
    @Autowired private MusicBrainzClient      musicBrainz;
    @Autowired private CircuitBreakerRegistry breakers;
    @Autowired private CacheManager           caches;

    @BeforeEach
    void reset() {
        API.resetAll();
        breakers.getAllCircuitBreakers().forEach(b -> b.reset());
        caches.getCacheNames().forEach(name -> caches.getCache(name).clear());
        API.stubFor(post("/token").willReturn(okJson("{\"access_token\":\"t1\",\"expires_in\":3600}")));
    }

    @AfterAll
    static void stop() {
        API.stop();
    }

    @Test
    void unFalloPasajeroSeReintentaUnaVez() {
        API.stubFor(get(urlPathEqualTo("/artists/a1")).inScenario("pasajero").whenScenarioStateIs(Scenario.STARTED)
                .willReturn(serverError()).willSetStateTo("recuperado"));
        API.stubFor(get(urlPathEqualTo("/artists/a1")).inScenario("pasajero").whenScenarioStateIs("recuperado")
                .willReturn(okJson("{\"name\":\"Rosalía\",\"popularity\":80}")));

        assertThat(spotify.artistDetail("a1").name()).isEqualTo("Rosalía");
        API.verify(2, getRequestedFor(urlPathEqualTo("/artists/a1")));
    }

    @Test
    void unaRespuestaLentaSeCortaConElTiempoLimite() {
        API.stubFor(get(urlPathEqualTo("/bit/artists/Lento"))
                .willReturn(okJson("{}").withFixedDelay(3000)));

        long start = System.nanoTime();
        assertThatThrownBy(() -> bandsintown.getArtist("Lento")).isInstanceOf(RetryableException.class);
        assertThat((System.nanoTime() - start) / 1_000_000).isLessThan(2500);
        API.verify(2, getRequestedFor(urlPathEqualTo("/bit/artists/Lento")));
    }

    @Test
    void unaConexionCortadaTambienSeReintenta() {
        API.stubFor(get(urlPathEqualTo("/mb/artist")).willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        assertThatThrownBy(() -> musicBrainz.searchArtists("Rosalía", 1)).isInstanceOf(RetryableException.class);
        // El cliente HTTP del JDK repite por su cuenta los GET cortados: puede haber más de dos
        API.verify(moreThanOrExactly(2), getRequestedFor(urlPathEqualTo("/mb/artist")));
    }

    @Test
    void conLaApiCaidaElCircuitoSeAbreYDejaDeLlamar() {
        API.stubFor(get(urlPathMatching("/bit/artists/.*")).willReturn(serverError()));

        for (int i = 0; i < 3; i++) {
            String artist = "a" + i;
            assertThatThrownBy(() -> bandsintown.getArtist(artist)).isInstanceOfAny(
                    FeignException.InternalServerError.class, CallNotPermittedException.class);
        }

        int calls = API.getAllServeEvents().size();
        assertThatThrownBy(() -> bandsintown.getArtist("otro")).isInstanceOf(CallNotPermittedException.class);
        assertThat(API.getAllServeEvents()).hasSize(calls).hasSize(5);
    }

    @Test
    void unArtistaQueNoExisteNiSeReintentaNiAbreElCircuito() {
        API.stubFor(get(urlPathMatching("/bit/artists/.*")).willReturn(aResponse().withStatus(404)));

        for (int i = 0; i < 12; i++) {
            assertThatThrownBy(() -> bandsintown.getArtist("nadie")).isInstanceOf(FeignException.NotFound.class);
        }
        API.verify(12, getRequestedFor(urlPathEqualTo("/bit/artists/nadie")));
    }

    @Test
    void unLimiteDePeticionesNoSeReintenta() {
        API.stubFor(get(urlPathEqualTo("/artists/a1")).willReturn(aResponse().withStatus(429)));

        assertThatThrownBy(() -> spotify.artistDetail("a1")).isInstanceOf(FeignException.TooManyRequests.class);
        API.verify(1, getRequestedFor(urlPathEqualTo("/artists/a1")));
    }

    @Test
    void lasBusquedasSeGuardanYSeSirvenAunqueElCircuitoEsteAbierto() {
        API.stubFor(get(urlPathEqualTo("/search")).willReturn(okJson("{\"artists\":{\"items\":[]}}")));

        spotify.searchArtists("rosalia", 5);
        breakers.circuitBreaker("spotify").transitionToOpenState();
        assertThat(spotify.searchArtists("rosalia", 5).artists().items()).isEmpty();

        API.verify(1, getRequestedFor(urlPathEqualTo("/search")));
        assertThatThrownBy(() -> spotify.searchArtists("otra", 5)).isInstanceOf(CallNotPermittedException.class);
    }

    @Test
    void elTokenSePideUnaVezYSeRenuevaSiSpotifyLoRechaza() {
        tokens.getBearerToken();
        API.stubFor(post("/token").willReturn(okJson("{\"access_token\":\"t2\",\"expires_in\":3600}")));
        API.stubFor(get(urlPathEqualTo("/artists/a1")).willReturn(aResponse().withStatus(401)));
        API.stubFor(get(urlPathEqualTo("/artists/a1")).withHeader("Authorization", equalTo("Bearer t2"))
                .willReturn(okJson("{\"name\":\"Rosalía\"}")));
        API.resetRequests();

        // El token guardado puede ser ya el nuevo si otro test lo renovó: solo importa que acabe funcionando
        assertThat(spotify.artistDetail("a1").name()).isEqualTo("Rosalía");
        assertThat(spotify.artistDetail("a1").name()).isEqualTo("Rosalía");
        assertThat(API.findAll(postRequestedFor(urlPathEqualTo("/token")))).hasSizeLessThanOrEqualTo(1);
    }

    /** Con dos gestores de caché, las que no nombran el suyo tienen que usar el general. */
    @Test
    void lasCachesDeLosModulosExistenEnElGestorPorDefecto() {
        assertThat(caches.getCache("gresKArtistsByGenre")).isNotNull();
        assertThat(caches.getCache("shownArtists")).isNotNull();
    }
}
