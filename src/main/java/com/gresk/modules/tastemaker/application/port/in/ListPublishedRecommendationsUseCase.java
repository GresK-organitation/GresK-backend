package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un fan consulta lo que ha publicado un creador. */
public interface ListPublishedRecommendationsUseCase {

    PageResult<Recommendation> execute(UUID tastemakerId, PageQuery page);
}
