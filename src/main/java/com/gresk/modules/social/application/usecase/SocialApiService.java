package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.api.SocialApi;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SocialApiService implements SocialApi {

    private final UserFollowRepository follows;
    private final AccountVisibility visibility;

    @Override
    public List<UUID> findFollowing(UUID userId, int limit) {
        return follows.findFollowing(UserId.of(userId), PageQuery.first(limit)).map(UserId::value).content();
    }

    @Override
    public boolean canSeeActivityOf(UUID viewerId, UUID ownerId) {
        return visibility.canSee(UserId.of(viewerId), UserId.of(ownerId));
    }
}
