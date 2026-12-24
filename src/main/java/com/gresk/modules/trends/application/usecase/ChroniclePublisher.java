package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.FeedEntry;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.port.out.ChronicleRepository;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Guarda en una transacción lo nuevo de un medio. */
@Component
@RequiredArgsConstructor
class ChroniclePublisher {

    private final FeedSourceRepository feedSources;
    private final ChronicleRepository chronicles;

    /**
     * Se salta lo que ya se guardó, de este medio o de otro que publica el mismo artículo, y lo que no tiene título o enlace.
     *
     * @return cuántas ha publicado; ninguna si un admin ha rechazado el medio mientras se leía
     */
    @Transactional
    public int publishNew(FeedSourceId id, List<FeedEntry> entries) {
        FeedSource source = feedSources.findById(id).filter(FeedSource::isApproved).orElse(null);
        if (source == null) return 0;
        Instant now = Instant.now();
        List<FeedEntry> publishable = entries.stream().filter(FeedEntry::isPublishable).toList();
        Set<String> guids = new HashSet<>(chronicles.findKnownGuids(id, publishable.stream().map(FeedEntry::guid).toList()));
        Set<String> links = new HashSet<>(chronicles.findKnownLinks(publishable.stream().map(FeedEntry::link).toList()));
        List<Chronicle> fresh = new ArrayList<>();
        for (FeedEntry entry : publishable) {
            // Los conjuntos crecen con cada una: un feed también puede repetirse a sí mismo
            if (guids.contains(entry.guid()) || links.contains(entry.link())) continue;
            guids.add(entry.guid());
            links.add(entry.link());
            fresh.add(Chronicle.publish(entry, source, now));
        }
        chronicles.saveAll(fresh);
        source.markFetched(now);
        feedSources.save(source);
        return fresh.size();
    }
}
