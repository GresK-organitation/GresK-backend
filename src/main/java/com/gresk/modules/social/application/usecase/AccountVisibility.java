package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Quién puede ver la actividad de una cuenta. */
@Component
@RequiredArgsConstructor
class AccountVisibility {

    private final UserPrivacyRepository privacy;
    private final UserFollowRepository follows;

    boolean canSee(UserId viewerId, UserId ownerId) {
        return viewerId.equals(ownerId) || !privacy.isPrivate(ownerId) || follows.isFollowing(viewerId, ownerId);
    }

    /** De esas cuentas, las que no puede ver. */
    Set<UserId> hiddenFrom(UserId viewerId, Collection<UserId> ownerIds) {
        Set<UserId> hidden = new HashSet<>(privacy.findPrivateAmong(ownerIds));
        hidden.remove(viewerId);
        hidden.removeAll(follows.findFollowedAmong(viewerId, hidden));
        return hidden;
    }
}
