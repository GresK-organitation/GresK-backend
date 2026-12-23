package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.port.in.ListFollowedListsUseCase;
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
public class ListFollowedListsService implements ListFollowedListsUseCase {

    private final CuratedListRepository lists;
    private final CuratedListAccess access;

    @Override
    public PageResult<CuratedList> execute(UUID userId, PageQuery page) {
        UserId user = UserId.of(userId);
        return lists.findFollowedBy(user, access.hiddenAmong(lists.findOwnersFollowedBy(user), userId), page);
    }
}
