package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListShowNegotiationsUseCase;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ListShowNegotiationsService implements ListShowNegotiationsUseCase {

    private final ThreadNegotiationRepository negotiations;
    private final ShowApi shows;

    @Override
    public PageResult<ThreadNegotiation> execute(UUID showId, UUID promoterId, PageQuery page) {
        shows.get(showId, promoterId);
        return negotiations.findPageByShow(showId, PromoterId.of(promoterId), page);
    }
}
