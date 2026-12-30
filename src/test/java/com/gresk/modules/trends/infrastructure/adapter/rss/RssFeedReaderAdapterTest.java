package com.gresk.modules.trends.infrastructure.adapter.rss;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.gresk.modules.trends.domain.exception.FeedUnavailableException;
import com.gresk.modules.trends.domain.model.FeedEntry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.util.unit.DataSize;

import java.net.InetAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.temporaryRedirect;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Contra un servidor de verdad que se porta mal. */
class RssFeedReaderAdapterTest {

    private static final WireMockServer SITE = new WireMockServer(options().dynamicPort());
    private static final String RSS = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0"><channel><title>Medio</title><link>https://medio.example</link><description>d</description>%s</channel></rss>""";
    private static final String ITEM = """
            <item><title>Los Vientos &amp;amp; la sala</title><link>https://medio.example/a</link><guid>g1</guid>
            <pubDate>Tue, 01 Dec 2026 20:00:00 GMT</pubDate>
            <description><![CDATA[<p>Gran <b>noche</b></p><p>en Apolo<script>alert(1)</script><img src="x" onerror="alert(2)"></p>]]></description></item>""";

    /** El servidor de prueba está en esta máquina, que es justo lo que no se permite. */
    private final RssFeedReaderAdapter reader = reader(new FeedAddressGuard() {
        @Override
        void check(URI address) {}
    });

    @BeforeAll
    static void start() {
        SITE.start();
    }

    @AfterAll
    static void stop() {
        SITE.stop();
    }

    @BeforeEach
    void reset() {
        SITE.resetAll();
    }

    @Test
    void leeUnRssYDejaSoloElTexto() {
        SITE.stubFor(get("/feed").willReturn(ok(RSS.formatted(ITEM)).withHeader("Content-Type", "application/rss+xml")));

        assertThat(read("/feed")).containsExactly(new FeedEntry("g1", "Los Vientos & la sala", "Gran noche en Apolo", "https://medio.example/a",
                Instant.parse("2026-12-01T20:00:00Z")));
    }

    @Test
    void leeUnAtomSinResumenNiFechaDePublicacion() {
        SITE.stubFor(get("/feed").willReturn(ok("""
                <?xml version="1.0" encoding="UTF-8"?>
                <feed xmlns="http://www.w3.org/2005/Atom"><title>Medio</title><id>urn:m</id><updated>2026-12-02T10:00:00Z</updated>
                <entry><title>Crónica</title><id>urn:1</id><link href="https://medio.example/b"/><updated>2026-12-02T10:00:00Z</updated></entry></feed>""")));

        assertThat(read("/feed")).containsExactly(new FeedEntry("urn:1", "Crónica", "", "https://medio.example/b", Instant.parse("2026-12-02T10:00:00Z")));
    }

    @Test
    void respetaLaCodificacionYSoloMiraLasPrimeras() {
        String latin = RSS.formatted("<item><title>Canción</title><link>https://m.example/1</link></item>".repeat(4)).replace("UTF-8", "ISO-8859-1");
        SITE.stubFor(get("/feed").willReturn(aResponse().withBody(latin.getBytes(StandardCharsets.ISO_8859_1))));

        assertThat(read("/feed")).hasSize(3).allSatisfy(entry -> {
            assertThat(entry.title()).isEqualTo("Canción");
            assertThat(entry.publishedAt()).isNull();
        });
    }

    @Test
    void sigueLasRedireccionesPeroNoParaSiempre() {
        SITE.stubFor(get("/viejo").willReturn(temporaryRedirect("/feed")));
        SITE.stubFor(get("/feed").willReturn(ok(RSS.formatted(ITEM))));
        SITE.stubFor(get("/bucle").willReturn(temporaryRedirect("/bucle")));

        assertThat(read("/viejo")).hasSize(1);
        assertFails("/bucle", "Too many redirects");
    }

    @Test
    void loQueTardaPesaDemasiadoONoEsUnFeedNoSeLee() {
        SITE.stubFor(get("/lento").willReturn(ok(RSS.formatted(ITEM)).withFixedDelay(2_000)));
        SITE.stubFor(get("/a-gotas").willReturn(ok(RSS.formatted(ITEM.repeat(20))).withChunkedDribbleDelay(20, 4_000)));
        SITE.stubFor(get("/enorme").willReturn(ok("x".repeat(200_000))));
        SITE.stubFor(get("/web").willReturn(ok("<html><body>No soy un feed</body></html>")));
        SITE.stubFor(get("/roto").willReturn(aResponse().withStatus(500)));

        assertFails("/lento", "timed out");
        assertFails("/a-gotas", "too long");
        assertFails("/enorme", "too big");
        assertFails("/web", "");
        assertFails("/roto", "500");
    }

    @Test
    void unFeedNoPuedeLeerFicherosDelServidor() {
        SITE.stubFor(get("/xxe").willReturn(ok("""
                <?xml version="1.0"?><!DOCTYPE rss [<!ENTITY f SYSTEM "file:///etc/hosts">]>
                <rss version="2.0"><channel><title>&f;</title><link>https://m.example</link><description>d</description></channel></rss>""")));

        assertFails("/xxe", "DOCTYPE");
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:%d/feed", "http://127.0.0.1:%d/feed", "http://[::1]:%d/feed", "file:///etc/hosts", "no es una dirección"})
    void unaDireccionDeDentroNoSeAbre(String url) {
        SITE.stubFor(get("/feed").willReturn(ok(RSS.formatted(ITEM))));
        RssFeedReaderAdapter real = reader(new FeedAddressGuard());

        assertThatThrownBy(() -> real.read(url.formatted(SITE.port()))).isInstanceOf(FeedUnavailableException.class);
        assertThat(SITE.getAllServeEvents()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"8.8.8.8,true", "2001:4860:4860::8888,true", "100.128.0.1,true", "10.0.0.1,false", "172.16.0.1,false", "192.168.1.1,false",
            "169.254.169.254,false", "100.64.0.1,false", "0.0.0.1,false", "0.0.0.0,false", "224.0.0.1,false", "fd00::1,false", "fe80::1,false",
            "::ffff:127.0.0.1,false"})
    void soloValenLasDireccionesPublicas(String address, boolean expected) throws Exception {
        assertThat(FeedAddressGuard.isPublic(InetAddress.getByName(address))).isEqualTo(expected);
    }

    private static RssFeedReaderAdapter reader(FeedAddressGuard guard) {
        return new RssFeedReaderAdapter(new FeedProperties(3, Duration.ofSeconds(1), Duration.ofMillis(700), Duration.ofMillis(1_500),
                DataSize.ofKilobytes(100)), guard);
    }

    private List<FeedEntry> read(String path) {
        return reader.read(SITE.baseUrl() + path);
    }

    private void assertFails(String path, String reason) {
        assertThatThrownBy(() -> read(path)).isInstanceOf(FeedUnavailableException.class).hasMessageContaining(reason);
    }
}
