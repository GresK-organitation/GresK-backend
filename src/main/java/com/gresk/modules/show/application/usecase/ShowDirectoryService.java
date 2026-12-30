package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.api.ShowDirectoryApi;
import com.gresk.modules.show.api.ShowSummaryView;
import com.gresk.modules.show.domain.exception.ShowNotFoundException;
import com.gresk.modules.show.domain.port.out.ShowDirectoryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ShowDirectoryService implements ShowDirectoryApi {

    private final ShowDirectoryRepository shows;

    @Override
    public ShowSummaryView get(UUID showId, UUID promoterId) {
        return shows.find(showId, PromoterId.of(promoterId)).orElseThrow(() -> new ShowNotFoundException(showId));
    }

    @Override
    public List<ShowSummaryView> findOpen(UUID promoterId, int limit) {
        return shows.findOpen(PromoterId.of(promoterId), limit);
    }

    @Override
    public List<ShowSummaryView> search(UUID promoterId, String text, int limit) {
        return shows.search(PromoterId.of(promoterId), text, limit);
    }
}
