package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.port.in.StartExecutionUseCase;
import com.gresk.modules.show.domain.model.Show;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class StartExecutionService implements StartExecutionUseCase {

    private final OwnedShows ownedShows;

    @Override
    public Show execute(UUID showId, UUID promoterId) {
        return ownedShows.changeStatus(showId, promoterId, Show::startExecution);
    }
}
