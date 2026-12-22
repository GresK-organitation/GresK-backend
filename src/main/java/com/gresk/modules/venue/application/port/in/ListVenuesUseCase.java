package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.query.ListVenuesQuery;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.shared.domain.PageResult;

/** El catálogo de salas, por páginas. */
public interface ListVenuesUseCase {

    PageResult<Venue> execute(ListVenuesQuery query);
}
