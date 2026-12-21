package com.gresk.modules.social.domain.port.out;

import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;

import java.util.List;

public interface UserFollowRepository {
    void follow(UserId followerId, UserId followeeId);
    void unfollow(UserId followerId, UserId followeeId);
    boolean isFollowing(UserId followerId, UserId followeeId);
    long countFollowers(UserId userId);
    long countFollowing(UserId userId);
    List<UserId> findFollowerIds(UserId userId, PageQuery page);
    List<UserId> findFollowingIds(UserId userId, PageQuery page);
}
