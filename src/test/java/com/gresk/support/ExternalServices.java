package com.gresk.support;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.DynamicPropertyRegistry;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/**
 * Dobles de los servicios externos con URL configurable, compartidos por toda la suite:
 * WireMock hace de Spotify, MusicBrainz, Bandsintown, Google Calendar, Gmail, Outlook, Ollama, Anthropic y Cloudinary, y GreenMail de
 * servidor SMTP. Lo que un test no programe en {@link #HTTP} responde 404: nada sale a Internet.
 */
@TestConfiguration(proxyBeanMethods = false)
public class ExternalServices {

    public static final WireMockServer HTTP = new WireMockServer(options().dynamicPort());
    public static final GreenMail SMTP = new GreenMail(ServerSetup.SMTP.dynamicPort());

    static {
        HTTP.start();
        SMTP.start();
        stubDefaults();
    }

    /** Deja WireMock y GreenMail como al empezar; se llama antes de cada test. */
    static void reset() {
        HTTP.resetAll();
        stubDefaults();
        try {
            SMTP.purgeEmailFromAllMailboxes();
        } catch (com.icegreen.greenmail.store.FolderException e) {
            throw new IllegalStateException("No se pudieron vaciar los buzones de GreenMail", e);
        }
    }

    public static void registerUrls(DynamicPropertyRegistry registry) {
        registry.add("spotify.auth-url", () -> HTTP.baseUrl() + "/spotify/token");
        registry.add("spotify.api-url", () -> HTTP.baseUrl() + "/spotify");
        registry.add("musicbrainz.api-url", () -> HTTP.baseUrl() + "/musicbrainz");
        registry.add("bandsintown.api-url", () -> HTTP.baseUrl() + "/bandsintown");
        registry.add("gresk.agenda.google-calendar.api-url", () -> HTTP.baseUrl() + "/google");
        registry.add("gresk.agenda.google-calendar.oauth-url", () -> HTTP.baseUrl() + "/google-oauth");
        registry.add("gresk.agenda.outlook.graph-url", () -> HTTP.baseUrl() + "/graph");
        registry.add("gresk.agenda.outlook.login-url", () -> HTTP.baseUrl() + "/microsoft");
        registry.add("gresk.email.gmail.api-url", () -> HTTP.baseUrl() + "/gmail/");
        registry.add("gresk.email.gmail.token-url", () -> HTTP.baseUrl() + "/gmail-oauth/token");
        registry.add("spring.ai.ollama.base-url", () -> HTTP.baseUrl() + "/ollama");
        registry.add("spring.ai.anthropic.base-url", () -> HTTP.baseUrl() + "/anthropic");
        registry.add("spring.mail.host", () -> SMTP.getSmtp().getBindTo());
        registry.add("spring.mail.port", () -> SMTP.getSmtp().getPort());
    }

    @Bean
    @Primary
    Cloudinary cloudinaryDouble() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "test", "api_key", "test", "api_secret", "test",
                "upload_prefix", HTTP.baseUrl() + "/cloudinary"));
    }

    private static void stubDefaults() {
        HTTP.stubFor(post(urlPathMatching("/cloudinary/v1_1/test/[a-z]+/upload"))
                .willReturn(okJson("{\"public_id\":\"test/asset\"}")));
        HTTP.stubFor(post(urlPathMatching("/cloudinary/v1_1/test/[a-z]+/destroy"))
                .willReturn(okJson("{\"result\":\"ok\"}")));
    }
}
