package com.gresk.modules.social.infrastructure.web;

import com.gresk.modules.social.application.dto.FollowRequestView;
import com.gresk.modules.social.application.dto.FollowStatsView;
import com.gresk.modules.social.application.dto.UserSearchResultView;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.infrastructure.web.dto.FollowRequestResponse;
import com.gresk.modules.social.infrastructure.web.dto.FollowStatsResponse;
import com.gresk.modules.social.infrastructure.web.dto.UserSearchResultResponse;
import com.gresk.modules.social.infrastructure.web.dto.UserSummaryResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SocialResponseMapper {

    private final ImageUrlResolverPort imageUrlResolver;

    public UserSummaryResponse toResponse(UserSummary summary) {
        return new UserSummaryResponse(
                summary.id().value(),
                summary.name(),
                summary.city(),
                imageUrlResolver.resolveOrDefault(summary.avatarAssetId())
        );
    }

    public UserSearchResultResponse toResponse(UserSearchResultView view) {
        return new UserSearchResultResponse(
                toResponse(view.summary()), view.isPrivate(), view.viewerIsFollowing(), view.viewerHasPendingRequest());
    }

    public FollowStatsResponse toResponse(FollowStatsView view) {
        return new FollowStatsResponse(
                view.followersCount(), view.followingCount(),
                view.viewerIsFollowing(), view.viewerHasPendingRequest(), view.targetFollowsViewer());
    }

    public FollowRequestResponse toResponse(FollowRequestView view) {
        return new FollowRequestResponse(toResponse(view.requester()), view.requestedAt().toString());
    }
}
