package com.gresk.modules.social.domain.port.out;

import com.gresk.modules.user.domain.model.UserId;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface UserFollowRepository {
    void follow(UserId followerId, UserId followeeId);
    void unfollow(UserId followerId, UserId followeeId);
    boolean isFollowing(UserId followerId, UserId followeeId);
    long countFollowers(UserId userId);
    long countFollowing(UserId userId);
    List<UserId> findFollowerIds(UserId userId, PageRequest pageRequest);
    List<UserId> findFollowingIds(UserId userId, PageRequest pageRequest);
}
