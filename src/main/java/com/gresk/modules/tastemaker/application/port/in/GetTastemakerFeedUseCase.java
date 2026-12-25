package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un fan consulta lo último que han publicado los creadores a los que sigue. */
public interface GetTastemakerFeedUseCase {

    PageResult<Recommendation> execute(UUID userId, PageQuery page);
}
