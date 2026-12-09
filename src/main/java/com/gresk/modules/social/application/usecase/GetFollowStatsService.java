package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FollowStatsView;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetFollowStatsService {

    private final UserFollowRepository userFollowRepository;
    private final FollowRequestRepository followRequestRepository;

    public FollowStatsView execute(UserId viewerId, UserId targetId) {
        boolean viewerIsFollowing = userFollowRepository.isFollowing(viewerId, targetId);
        boolean viewerHasPendingRequest = !viewerIsFollowing && followRequestRepository.find(viewerId, targetId)
                .map(r -> r.isPending())
                .orElse(false);
        boolean targetFollowsViewer = userFollowRepository.isFollowing(targetId, viewerId);

        return new FollowStatsView(
                userFollowRepository.countFollowers(targetId),
                userFollowRepository.countFollowing(targetId),
                viewerIsFollowing,
                viewerHasPendingRequest,
                targetFollowsViewer
        );
    }
}
