package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.domain.exception.FeedUnavailableException;
import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.FeedEntry;
import com.gresk.modules.trends.domain.model.FeedSource;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

class IngestChroniclesServiceTest {

    private static final Instant DATE = Instant.parse("2026-12-01T00:00:00Z");

    private final InMemoryTrends store = new InMemoryTrends();
    private final Map<String, Supplier<List<FeedEntry>>> feeds = new HashMap<>();
    private final List<String> read = new ArrayList<>();
    private final IngestChroniclesService service = new IngestChroniclesService(store.sources, url -> {
        read.add(url);
        return feeds.get(url).get();
    }, new ChroniclePublisher(store.sources, store.chronicles));

    @Test
    void soloSeLeenLosMediosAprobados() {
        source("pendiente");
        source("rechazado").reject(UUID.randomUUID(), DATE);
        approved("aprobado", entry("g1", "a"));

        assertThat(service.execute()).isEqualTo(1);
        assertThat(read).containsExactly("https://aprobado.example/feed");
    }

    @Test
    void repetirLaLecturaNoDuplicaNada_niDevuelveLoOculto() {
        FeedSource source = approved("medio", entry("g1", "a"), entry("g2", "b"));
        assertThat(service.execute()).isEqualTo(2);
        store.chronicles.byId.values().iterator().next().hide();

        assertThat(service.execute()).isZero();
        assertThat(store.chronicles.byId).hasSize(2);
        assertThat(source.getLastFetchedAt()).isNotNull();
    }

    @Test
    void elMismoArticuloEnDosMediosODosVecesEnUno_saleUnaVez() {
        approved("uno", entry("g1", "a"), entry("g1", "otro-enlace"), entry("g3", "a"));
        approved("dos", entry("x9", "a"), entry("g1", "propio"));

        assertThat(service.execute()).isEqualTo(2);
        assertThat(store.chronicles.byId.values()).extracting(Chronicle::getLink).containsExactly(link("a"), link("propio"));
    }

    @Test
    void loQueNoTieneTituloOEnlaceSeSalta_yLoDemasSale() {
        approved("medio", new FeedEntry("g1", null, "Resumen", link("a"), DATE), new FeedEntry("g2", "Título", "", "javascript:alert(1)", DATE), entry("g3", "c"));

        assertThat(service.execute()).isEqualTo(1);
    }

    @Test
    void unMedioCaidoNoFrenaALosDemas_yNoConstaComoLeido() {
        FeedSource broken = approved("caido");
        feeds.put(broken.getFeedUrl(), () -> {
            throw new FeedUnavailableException("caído", null);
        });
        approved("medio", entry("g1", "a"));

        assertThat(service.execute()).isEqualTo(1);
        assertThat(broken.getLastFetchedAt()).isNull();
    }

    @Test
    void siSeRechazaMientrasSeLee_noSePublicaNada() {
        FeedSource source = approved("medio");
        feeds.put(source.getFeedUrl(), () -> {
            source.reject(UUID.randomUUID(), DATE);
            return List.of(entry("g1", "a"));
        });

        assertThat(service.execute()).isZero();
        assertThat(store.chronicles.byId).isEmpty();
    }

    private FeedSource source(String name) {
        FeedSource source = FeedSource.register(name, "https://" + name + ".example/feed", null, DATE);
        store.sources.save(source);
        return source;
    }

    private FeedSource approved(String name, FeedEntry... entries) {
        FeedSource source = source(name);
        source.approve(UUID.randomUUID(), DATE);
        feeds.put(source.getFeedUrl(), () -> List.of(entries));
        return source;
    }

    private static FeedEntry entry(String guid, String path) {
        return new FeedEntry(guid, "Título " + guid, "Resumen", link(path), DATE);
    }

    private static String link(String path) {
        return "https://articulos.example/" + path;
    }
}
