package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un fan descubre listas públicas. */
public interface DiscoverCuratedListsUseCase {

    PageResult<CuratedList> execute(UUID viewerId, PageQuery page);
}
