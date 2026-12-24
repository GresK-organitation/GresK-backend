package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** Cualquiera ve las crónicas publicadas, la más reciente primero. */
public interface ListPublishedChroniclesUseCase {

    PageResult<Chronicle> execute(PageQuery page);
}
