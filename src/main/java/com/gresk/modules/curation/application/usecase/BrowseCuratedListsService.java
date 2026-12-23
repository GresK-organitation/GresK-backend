package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.port.in.DiscoverCuratedListsUseCase;
import com.gresk.modules.curation.application.port.in.GetCuratedListUseCase;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BrowseCuratedListsService implements GetCuratedListUseCase, DiscoverCuratedListsUseCase {

    private final CuratedListRepository lists;
    private final CuratedListAccess access;

    @Override
    public CuratedList execute(UUID listId, UUID viewerId) {
        return access.visible(listId, viewerId);
    }

    @Override
    public PageResult<CuratedList> execute(UUID viewerId, PageQuery page) {
        return lists.findPublic(access.hiddenAmong(lists.findPublicOwners(), viewerId), page);
    }
}
