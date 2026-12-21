package com.gresk.modules.curation.application.usecase;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListFollowersUseCase {

    private final ListFollowerRepository followerRepository;
    private final CuratedListAccessGuard accessGuard;

    @Transactional(readOnly = true)
    public PageResult<UserId> execute(String listId, String requesterUserId, int page, int size) {
        CuratedListId id = CuratedListId.of(listId);
        accessGuard.requireVisible(id, UserId.from(requesterUserId));
        PageQuery query = PageQuery.of(page, size);
        return new PageResult<>(followerRepository.findFollowerUserIds(id, query), query, followerRepository.countFollowers(id));
    }
}
