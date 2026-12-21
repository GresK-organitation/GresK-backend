package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.shared.domain.id.UserId;

import java.util.List;

/**
 * No existe en el repo un follow graph genérico que reutilizar — el único
 * follow real (curation.ListFollowerRepository) está atado 1:1 a
 * CuratedListId. Este port reproduce exactamente esa misma forma para el
 * agregado propio TastemakerProfile.
 */
public interface TastemakerFollowerRepository {
    void follow(TastemakerId tastemakerId, UserId userId);
    void unfollow(TastemakerId tastemakerId, UserId userId);
    boolean isFollowing(TastemakerId tastemakerId, UserId userId);
    long countFollowers(TastemakerId tastemakerId);

    List<UserId> findFollowerUserIds(TastemakerId tastemakerId, PageQuery page);

    List<TastemakerId> findFollowedTastemakerIds(UserId userId, PageQuery page);
    long countFollowed(UserId userId);
}
