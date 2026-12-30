package com.gresk.modules.social.application.port.in;

import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Quién sigue a una persona. Si su cuenta es privada, solo lo ven ella y sus seguidores. */
public interface ListFollowersUseCase {

    PageResult<UserView> followersOf(UUID userId, UUID viewerId, PageQuery page);
}
