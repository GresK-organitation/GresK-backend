package com.gresk.modules.curation.application.usecase;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * list_followers.list_id has ON DELETE CASCADE on curated_lists, so every
 * followed id here is guaranteed to still resolve to an existing list.
 */
@Service
@RequiredArgsConstructor
public class ListFollowedListsUseCase {

    private final ListFollowerRepository followerRepository;
    private final CuratedListRepository  listRepository;

    @Transactional(readOnly = true)
    public PageResult<CuratedList> execute(String userId, int page, int size) {
        UserId user = UserId.from(userId);
        PageQuery query = PageQuery.of(page, size);
        return new PageResult<>(followerRepository.findFollowedListIds(user, query), query, followerRepository.countFollowed(user))
                .map(id -> listRepository.findById(id).orElseThrow());
    }
}
