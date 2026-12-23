package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.port.in.UnfollowUserUseCase;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UnfollowUserService implements UnfollowUserUseCase {

    private final UserFollowRepository follows;
    private final FollowRequestRepository requests;

    @Override
    public void execute(UUID followerId, UUID followeeId) {
        UserId follower = UserId.of(followerId);
        UserId followee = UserId.of(followeeId);
        if (!follows.unfollow(follower, followee)) requests.deletePending(follower, followee);
    }
}
