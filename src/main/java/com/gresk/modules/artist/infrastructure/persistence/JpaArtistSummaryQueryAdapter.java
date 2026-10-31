package com.gresk.modules.artist.infrastructure.persistence;

import com.gresk.modules.artist.domain.model.ArtistSummary;
import com.gresk.modules.artist.domain.port.out.ArtistSummaryQueryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaArtistSummaryQueryAdapter implements ArtistSummaryQueryPort {

    private final ArtistSummaryQueryRepository repository;

    @Override
    public Map<String, ArtistSummary> findByPromoterId(PromoterId promoterId, Instant now) {
        UUID promoter = promoterId.value();

        Map<UUID, ArtistSummaryQueryRepository.NextGigRow> next = new HashMap<>();
        repository.findNextGigs(promoter, now).forEach(r -> next.put(r.getArtistId(), r));

        Map<UUID, Long> last = new HashMap<>();
        repository.findLastGigs(promoter, now).forEach(r -> last.put(r.getArtistId(), r.getDateMs()));

        Map<UUID, Long> alerts = new HashMap<>();
        repository.countUnreadDocumentAlerts(promoter).forEach(r -> alerts.put(r.getArtistId(), r.getTotal()));

        Map<UUID, Long> contracts = new HashMap<>();
        repository.countOpenContracts(promoter).forEach(r -> contracts.put(r.getArtistId(), r.getTotal()));

        Set<UUID> ids = new HashSet<>(next.keySet());
        ids.addAll(last.keySet());
        ids.addAll(alerts.keySet());
        ids.addAll(contracts.keySet());

        Map<String, ArtistSummary> result = new HashMap<>();
        for (UUID id : ids) {
            var n = next.get(id);
            Long lastMs = last.get(id);
            result.put(id.toString(), new ArtistSummary(
                    n != null ? n.getKind()  : null,
                    n != null ? n.getRefId() : null,
                    n != null ? n.getTitle() : null,
                    n != null ? n.getCity()  : null,
                    n != null && n.getDateMs() != null ? Instant.ofEpochMilli(n.getDateMs()) : null,
                    lastMs != null ? Instant.ofEpochMilli(lastMs) : null,
                    alerts.getOrDefault(id, 0L).intValue(),
                    contracts.getOrDefault(id, 0L).intValue()
            ));
        }
        return result;
    }
}
