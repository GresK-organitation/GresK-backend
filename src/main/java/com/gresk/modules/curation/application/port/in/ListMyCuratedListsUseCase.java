package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un fan consulta sus listas. */
public interface ListMyCuratedListsUseCase {

    PageResult<CuratedList> execute(UUID ownerId, PageQuery page);
}
