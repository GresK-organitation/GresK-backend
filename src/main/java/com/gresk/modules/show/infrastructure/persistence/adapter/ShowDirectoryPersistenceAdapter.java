package com.gresk.modules.show.infrastructure.persistence.adapter;

import com.gresk.modules.show.api.ShowSummaryView;
import com.gresk.modules.show.domain.port.out.ShowDirectoryRepository;
import com.gresk.modules.show.infrastructure.persistence.repository.ShowDirectoryJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.LikePattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowDirectoryPersistenceAdapter implements ShowDirectoryRepository {

    private final ShowDirectoryJpaRepository jpa;

    @Override
    public Optional<ShowSummaryView> find(UUID showId, PromoterId promoterId) {
        return jpa.findSummary(showId, promoterId.value());
    }

    @Override
    public List<ShowSummaryView> findOpen(PromoterId promoterId, int limit) {
        return jpa.findOpen(promoterId.value(), Limit.of(limit));
    }

    @Override
    public List<ShowSummaryView> search(PromoterId promoterId, String text, int limit) {
        return jpa.search(promoterId.value(), LikePattern.contains(text), Limit.of(limit));
    }
}
