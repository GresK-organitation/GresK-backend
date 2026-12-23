package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.port.in.ListShowsUseCase;
import com.gresk.modules.show.application.query.ListShowsQuery;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListShowsService implements ListShowsUseCase {

    private final ShowRepository shows;

    @Override
    public PageResult<Show> execute(ListShowsQuery query) {
        return shows.findByPromoter(PromoterId.of(query.promoterId()), query.status(), query.page());
    }
}
