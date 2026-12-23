package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

/** Quién sigue a cada creador. Las listas van de lo más reciente a lo más antiguo. */
public interface TastemakerFollowerRepository {

    /** No hace nada si ya le seguía. */
    void follow(TastemakerId tastemakerId, UserId userId);

    /** No hace nada si no le seguía. */
    void unfollow(TastemakerId tastemakerId, UserId userId);

    PageResult<UserId> findFollowers(TastemakerId tastemakerId, PageQuery page);

    PageResult<TastemakerId> findFollowed(UserId userId, PageQuery page);
}
