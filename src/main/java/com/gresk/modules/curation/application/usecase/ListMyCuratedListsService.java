package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.port.in.ListMyCuratedListsUseCase;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListMyCuratedListsService implements ListMyCuratedListsUseCase {

    private final CuratedListRepository lists;

    @Override
    public PageResult<CuratedList> execute(UUID ownerId, PageQuery page) {
        return lists.findByOwner(UserId.of(ownerId), page);
    }
}
