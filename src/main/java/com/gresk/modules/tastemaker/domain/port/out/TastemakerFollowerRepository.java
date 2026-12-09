package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.data.domain.PageRequest;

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

    List<UserId> findFollowerUserIds(TastemakerId tastemakerId, PageRequest pageRequest);

    List<TastemakerId> findFollowedTastemakerIds(UserId userId, PageRequest pageRequest);
    long countFollowed(UserId userId);
}
