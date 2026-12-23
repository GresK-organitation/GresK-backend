package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Quién puede ver la actividad de una cuenta. */
@Component
@RequiredArgsConstructor
class AccountVisibility {

    private final UserPrivacyRepository privacy;
    private final UserFollowRepository follows;

    boolean canSee(UserId viewerId, UserId ownerId) {
        return viewerId.equals(ownerId) || !privacy.isPrivate(ownerId) || follows.isFollowing(viewerId, ownerId);
    }
}
