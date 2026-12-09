package com.gresk.modules.overview.application;

import com.gresk.modules.overview.domain.port.out.OverviewQueryPort;
import com.gresk.modules.overview.domain.port.out.OverviewQueryPort.UnassignedRows;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Cola "Sin asignar": emails y contratos pendientes de vincular a una producción o de marcar como generales. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UnassignedQueueUseCase {

    private static final int LIMIT = 100;

    private final OverviewQueryPort query;

    public UnassignedRows execute(UUID promoterId) {
        return query.unassigned(promoterId, LIMIT);
    }
}
