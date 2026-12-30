package com.gresk.modules.curation.application.port.in;

import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.UUID;

/** Un fan consulta quién sigue una lista que puede ver. */
public interface ListListFollowersUseCase {

    PageResult<UserId> execute(UUID listId, UUID viewerId, PageQuery page);
}
