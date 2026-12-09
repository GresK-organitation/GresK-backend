package com.gresk.modules.overview.application;

import com.gresk.modules.overview.domain.port.out.OverviewQueryPort;
import com.gresk.modules.overview.domain.port.out.OverviewQueryPort.SearchHit;
import com.gresk.modules.overview.domain.port.out.OverviewQueryPort.SearchRows;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Búsqueda global (producciones, artistas, contratos y emails) de la promotora. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GlobalSearchUseCase {

    static final int MIN_QUERY_LENGTH = 2;
    static final int LIMIT_PER_GROUP = 5;

    private final OverviewQueryPort query;

    public SearchRows execute(UUID promoterId, String q) {
        if (q == null || q.trim().length() < MIN_QUERY_LENGTH) {
            return new SearchRows(List.<SearchHit>of(), List.of(), List.of(), List.of());
        }
        return query.search(promoterId, q, LIMIT_PER_GROUP);
    }
}
