package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.IngestChroniclesUseCase;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.port.out.FeedReaderPort;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Lee cada feed sin transacción abierta y guarda lo suyo en una propia ({@link ChroniclePublisher}). */
@Slf4j
@Service
@RequiredArgsConstructor
public class IngestChroniclesService implements IngestChroniclesUseCase {

    private final FeedSourceRepository feedSources;
    private final FeedReaderPort feeds;
    private final ChroniclePublisher publisher;

    @Override
    public int execute() {
        return feedSources.findApproved().stream().mapToInt(this::ingest).sum();
    }

    /** Captura cualquier fallo a propósito: un medio que no responde, o cuyo contenido no se puede guardar, no frena a los demás. */
    private int ingest(FeedSource source) {
        try {
            return publisher.publishNew(source.getId(), feeds.read(source.getFeedUrl()));
        } catch (RuntimeException e) {
            log.warn("No se han podido traer las crónicas del medio {}; se vuelve a intentar en la próxima lectura", source.getId().value(), e);
            return 0;
        }
    }
}
