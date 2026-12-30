package com.gresk.modules.social.application.port.in;

import com.gresk.modules.social.application.dto.FollowRequestDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las solicitudes que esperan mi respuesta, la más reciente primero. */
public interface ListFollowRequestsUseCase {

    PageResult<FollowRequestDetails> execute(UUID targetId, PageQuery page);
}
