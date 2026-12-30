package com.gresk.modules.social.application.port.in;

import com.gresk.modules.social.application.dto.FoundUser;
import com.gresk.shared.domain.PageQuery;

import java.util.List;
import java.util.UUID;

/** Busca personas por nombre o ciudad. Quien busca no sale en los resultados. */
public interface SearchUsersUseCase {

    List<FoundUser> execute(UUID viewerId, String text, PageQuery page);
}
