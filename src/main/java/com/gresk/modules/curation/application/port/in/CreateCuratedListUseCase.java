package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.application.command.CreateCuratedListCommand;
import com.gresk.modules.curation.domain.model.CuratedList;

/** Un fan crea una lista vacía. */
public interface CreateCuratedListUseCase {

    CuratedList execute(CreateCuratedListCommand command);
}
