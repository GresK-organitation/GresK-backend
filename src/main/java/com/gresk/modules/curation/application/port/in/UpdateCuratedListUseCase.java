package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.application.command.UpdateCuratedListCommand;
import com.gresk.modules.curation.domain.model.CuratedList;

/** Su dueño cambia el título, la descripción o quién la ve. */
public interface UpdateCuratedListUseCase {

    CuratedList execute(UpdateCuratedListCommand command);
}
