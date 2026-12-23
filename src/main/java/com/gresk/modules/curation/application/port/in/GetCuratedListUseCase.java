package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.domain.model.CuratedList;

import java.util.UUID;

/** Un fan abre una lista suya o que pueda ver. */
public interface GetCuratedListUseCase {

    CuratedList execute(UUID listId, UUID viewerId);
}
