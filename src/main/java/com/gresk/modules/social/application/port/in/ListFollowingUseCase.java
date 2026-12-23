package com.gresk.modules.social.application.port.in;

import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** A quién sigue una persona. Si su cuenta es privada, solo lo ven ella y sus seguidores. */
public interface ListFollowingUseCase {

    PageResult<UserView> followedBy(UUID userId, UUID viewerId, PageQuery page);
}
