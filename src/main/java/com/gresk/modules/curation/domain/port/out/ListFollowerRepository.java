package com.gresk.modules.curation.domain.port.out;

import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

/** Quién sigue cada lista. */
public interface ListFollowerRepository {

    /** No hace nada si ya la seguía. */
    void follow(CuratedListId listId, UserId userId);

    /** No hace nada si no la seguía. */
    void unfollow(CuratedListId listId, UserId userId);

    /** El último en seguirla, primero. */
    PageResult<UserId> findFollowers(CuratedListId listId, PageQuery page);
}
