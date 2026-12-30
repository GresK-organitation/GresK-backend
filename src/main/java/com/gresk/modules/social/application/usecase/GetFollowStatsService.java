package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FollowStats;
import com.gresk.modules.social.application.port.in.GetFollowStatsUseCase;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetFollowStatsService implements GetFollowStatsUseCase {

    private final UserFollowRepository follows;
    private final FollowRequestRepository requests;

    @Override
    public FollowStats execute(UUID viewerId, UUID userId) {
        UserId viewer = UserId.of(viewerId);
        UserId user = UserId.of(userId);
        boolean following = follows.isFollowing(viewer, user);
        boolean pending = !following && requests.find(viewer, user).filter(FollowRequest::isPending).isPresent();
        return new FollowStats(follows.countFollowers(user), follows.countFollowing(user), following, pending,
                follows.isFollowing(user, viewer));
    }
}
