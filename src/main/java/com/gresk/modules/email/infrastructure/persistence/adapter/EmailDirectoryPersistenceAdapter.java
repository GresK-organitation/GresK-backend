package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.email.domain.port.out.EmailDirectoryRepository;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailDirectoryJpaRepository;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.LikePattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmailDirectoryPersistenceAdapter implements EmailDirectoryRepository {

    private final EmailDirectoryJpaRepository jpa;

    @Override
    public List<EmailSummaryView> findByShow(UUID showId, UUID eventId, PromoterId promoterId, int limit) {
        return jpa.findByShow(showId, eventId, promoterId.value(), Limit.of(limit));
    }

    @Override
    public List<EmailSummaryView> findUnassigned(PromoterId promoterId, int limit) {
        return jpa.findUnassigned(promoterId.value(), Limit.of(limit));
    }

    @Override
    public int countUnassigned(PromoterId promoterId) {
        return jpa.countByPromoterIdAndLinkStatus(promoterId.value(), LinkStatus.UNASSIGNED);
    }

    @Override
    public List<EmailSummaryView> search(PromoterId promoterId, String text, int limit) {
        return jpa.search(promoterId.value(), LikePattern.contains(text), Limit.of(limit));
    }
}
