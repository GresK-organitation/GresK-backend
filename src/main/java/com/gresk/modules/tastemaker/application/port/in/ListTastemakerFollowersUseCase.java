package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.UUID;

/** Un fan consulta quién sigue a un creador. */
public interface ListTastemakerFollowersUseCase {

    PageResult<UserId> execute(UUID tastemakerId, PageQuery page);
}
