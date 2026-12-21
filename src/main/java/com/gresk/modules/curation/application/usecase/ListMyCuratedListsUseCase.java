package com.gresk.modules.curation.application.usecase;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.curation.application.query.ListMyCuratedListsQuery;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.port.out.CuratedListFilter;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListMyCuratedListsUseCase {

    private final CuratedListRepository repository;

    @Transactional(readOnly = true)
    public PageResult<CuratedList> execute(ListMyCuratedListsQuery query) {
        return repository.findAll(toFilter(query), PageQuery.of(query.page(), query.size()));
    }

    private CuratedListFilter toFilter(ListMyCuratedListsQuery query) {
        return CuratedListFilter.ownedBy(UserId.from(query.userId()));
    }
}
