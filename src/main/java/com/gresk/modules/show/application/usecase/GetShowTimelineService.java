package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.port.in.GetShowTimelineUseCase;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.port.out.ShowLogRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetShowTimelineService implements GetShowTimelineUseCase {

    private final OwnedShows ownedShows;
    private final ShowLogRepository log;

    @Override
    public PageResult<ShowLogEntry> execute(UUID showId, UUID promoterId, PageQuery page) {
        return log.findByShow(ownedShows.find(showId, promoterId).getId(), page);
    }
}
