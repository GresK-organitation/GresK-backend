package com.gresk.modules.social.infrastructure.web.mapper;

import com.gresk.modules.social.application.dto.FollowRequestDetails;
import com.gresk.modules.social.application.dto.FollowStats;
import com.gresk.modules.social.application.dto.FoundUser;
import com.gresk.modules.social.infrastructure.web.dto.FollowRequestResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowStatsResponse;
import com.gresk.modules.social.infrastructure.web.dto.UserSearchResultResponse;
import com.gresk.modules.social.infrastructure.web.dto.UserSummaryResponse;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SocialWebMapper {

    private final ImageUrlResolverPort images;

    public UserSummaryResponse toResponse(UserView user) {
        return new UserSummaryResponse(user.id(), user.name(), user.city(), images.resolveOrDefault(AssetId.of(user.avatarAssetId())));
    }

    public UserSearchResultResponse toResponse(FoundUser found) {
        return new UserSearchResultResponse(toResponse(found.user()), found.isPrivate(), found.viewerIsFollowing(), found.viewerHasPendingRequest());
    }

    public FollowStatsResponse toResponse(FollowStats stats) {
        return new FollowStatsResponse(stats.followers(), stats.following(), stats.viewerIsFollowing(), stats.viewerHasPendingRequest(),
                stats.targetFollowsViewer());
    }

    public FollowRequestResponse toResponse(FollowRequestDetails request) {
        return new FollowRequestResponse(toResponse(request.requester()), request.requestedAt());
    }
}
