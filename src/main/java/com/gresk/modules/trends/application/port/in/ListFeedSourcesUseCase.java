package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** Un admin ve los medios, en cualquier estado y el último registrado primero. */
public interface ListFeedSourcesUseCase {

    PageResult<FeedSource> execute(PageQuery page);
}
