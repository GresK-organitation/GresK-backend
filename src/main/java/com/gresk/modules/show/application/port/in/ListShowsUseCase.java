package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.query.ListShowsQuery;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.shared.domain.PageResult;

/** Las producciones de una promotora, la más reciente primero. */
public interface ListShowsUseCase {
    PageResult<Show> execute(ListShowsQuery query);
}
