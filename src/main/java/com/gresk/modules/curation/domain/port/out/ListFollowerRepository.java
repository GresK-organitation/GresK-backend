package com.gresk.modules.curation.domain.port.out;

import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.shared.domain.id.UserId;

import java.util.List;

public interface ListFollowerRepository {
    void follow(CuratedListId listId, UserId userId);
    void unfollow(CuratedListId listId, UserId userId);
    boolean isFollowing(CuratedListId listId, UserId userId);
    long countFollowers(CuratedListId listId);

    List<UserId> findFollowerUserIds(CuratedListId listId, PageQuery page);

    List<CuratedListId> findFollowedListIds(UserId userId, PageQuery page);
    long countFollowed(UserId userId);
}
