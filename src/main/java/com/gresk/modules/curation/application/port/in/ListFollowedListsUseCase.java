package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Un fan consulta las listas que sigue. */
public interface ListFollowedListsUseCase {

    PageResult<CuratedList> execute(UUID userId, PageQuery page);
}
