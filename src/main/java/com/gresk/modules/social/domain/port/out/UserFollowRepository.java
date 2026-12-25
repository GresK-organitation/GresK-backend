package com.gresk.modules.social.domain.port.out;

import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.Set;

/** Quién sigue a quién. Las listas van de lo más reciente a lo más antiguo. */
public interface UserFollowRepository {

    /** @return {@code false} si ya le seguía */
    boolean follow(UserId followerId, UserId followeeId);

    /** @return {@code false} si no le seguía */
    boolean unfollow(UserId followerId, UserId followeeId);

    boolean isFollowing(UserId followerId, UserId followeeId);

    /** A cuáles de esas personas sigue. */
    Set<UserId> findFollowedAmong(UserId followerId, Collection<UserId> userIds);

    long countFollowers(UserId userId);

    long countFollowing(UserId userId);

    PageResult<UserId> findFollowers(UserId userId, PageQuery page);

    PageResult<UserId> findFollowing(UserId userId, PageQuery page);
}
