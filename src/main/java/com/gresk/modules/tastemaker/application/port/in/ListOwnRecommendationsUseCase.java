package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un creador consulta todas sus recomendaciones, también los borradores y las retiradas. */
public interface ListOwnRecommendationsUseCase {

    PageResult<Recommendation> execute(UUID tastemakerId, UUID accountId, PageQuery page);
}
